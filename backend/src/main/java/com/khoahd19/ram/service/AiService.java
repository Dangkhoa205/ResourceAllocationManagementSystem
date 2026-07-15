package com.khoahd19.ram.service;

import com.khoahd19.ram.dto.AvailableResource;
import com.khoahd19.ram.dto.EmployeeUtilization;
import com.khoahd19.ram.repository.AllocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI Bonus Features: lightweight natural-language assistant over allocation data.
 * Parses the user's query (Vietnamese or English) with heuristics, then answers
 * from live utilization data. No external LLM call is needed, so it runs offline;
 * the same service can be swapped to call a real LLM API later.
 */
@Service
@Transactional(readOnly = true)
public class AiService {

    private static final Pattern PERCENT_PATTERN = Pattern.compile("(\\d{1,3})\\s*%");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d{1,3})");
    private static final List<String> KNOWN_SKILLS = List.of(
            "java", "react", "python", ".net", "dotnet", "angular", "node",
            "developer", "tester", "qa", "ba", "devops", "designer", "pm");

    private final AllocationRepository allocationRepository;

    public AiService(AllocationRepository allocationRepository) {
        this.allocationRepository = allocationRepository;
    }

    /**
     * Example query: "Tìm Java Developer còn tối thiểu 50% available."
     */
    public Map<String, Object> recommendResources(String query) {
        int minAvailable = extractPercent(query, 50);
        List<String> skills = extractSkills(query);

        List<AvailableResource> matches = allocationRepository.employeeUtilization().stream()
                .filter(u -> u.available() >= minAvailable)
                .filter(u -> matchesSkills(u, skills))
                .sorted((a, b) -> Long.compare(b.available(), a.available()))
                .map(AvailableResource::from)
                .toList();

        List<Map<String, Object>> recommended = matches.stream()
                .map(r -> Map.<String, Object>of(
                        "employee", r.fullName(),
                        "role", r.role(),
                        "available", r.available()))
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("query", query);
        response.put("criteria", Map.of(
                "minAvailable", minAvailable,
                "skills", skills.isEmpty() ? List.of("any") : skills));
        response.put("recommendedResources", recommended);
        response.put("summary", recommended.isEmpty()
                ? "No resource matches the criteria (available >= " + minAvailable + "%)."
                : "Found " + recommended.size() + " resource(s) with at least "
                  + minAvailable + "% availability.");
        return response;
    }

    /**
     * Example query: "Sprint tới cần thêm 2 Java Developer."
     */
    public Map<String, Object> detectRisk(String query) {
        int neededResources = extractFirstNumber(query, 1);
        List<String> skills = extractSkills(query);

        List<EmployeeUtilization> all = allocationRepository.employeeUtilization();
        List<EmployeeUtilization> team = all.stream()
                .filter(u -> matchesSkills(u, skills))
                .toList();
        if (team.isEmpty()) {
            team = all;
        }

        long teamCapacity = team.size() * 100L;
        long usedCapacity = team.stream().mapToLong(EmployeeUtilization::totalAllocation).sum();
        long usagePercent = teamCapacity == 0 ? 0 : Math.round(usedCapacity * 100.0 / teamCapacity);
        long availableOver50 = team.stream().filter(u -> u.available() >= 50).count();
        long overloaded = team.stream().filter(u -> u.totalAllocation() > 90).count();

        List<String> risks = new ArrayList<>();
        if (usagePercent >= 90) {
            risks.add("Team is using " + usagePercent + "% of total capacity.");
        }
        if (availableOver50 < neededResources) {
            risks.add("Only " + availableOver50 + " resource(s) available over 50%, but "
                      + neededResources + " needed.");
        }
        if (overloaded > 0) {
            risks.add(overloaded + " employee(s) are overloaded (allocation > 90%).");
        }

        String riskLevel;
        if (risks.size() >= 2) {
            riskLevel = "HIGH";
        } else if (risks.size() == 1) {
            riskLevel = "MEDIUM";
        } else {
            riskLevel = "LOW";
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("query", query);
        response.put("teamSize", team.size());
        response.put("capacityUsagePercent", usagePercent);
        response.put("resourcesAvailableOver50", availableOver50);
        response.put("riskLevel", riskLevel);
        response.put("risks", risks.isEmpty()
                ? List.of("No significant risk detected. Team has enough capacity.")
                : risks);
        return response;
    }

    private int extractPercent(String query, int defaultValue) {
        Matcher matcher = PERCENT_PATTERN.matcher(query);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return extractFirstNumber(query, defaultValue);
    }

    private int extractFirstNumber(String query, int defaultValue) {
        Matcher matcher = NUMBER_PATTERN.matcher(query);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return defaultValue;
    }

    private List<String> extractSkills(String query) {
        String lower = query.toLowerCase(Locale.ROOT);
        return KNOWN_SKILLS.stream().filter(lower::contains).toList();
    }

    private boolean matchesSkills(EmployeeUtilization utilization, List<String> skills) {
        if (skills.isEmpty()) {
            return true;
        }
        String role = utilization.role() == null ? "" : utilization.role().toLowerCase(Locale.ROOT);
        return skills.stream().anyMatch(role::contains);
    }
}
