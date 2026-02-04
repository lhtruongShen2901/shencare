package com.petcare.shen.service;

import com.petcare.shen.entity.Medicine;
import com.petcare.shen.repository.CustomerRepository;
import com.petcare.shen.repository.InvoiceRepository;
import com.petcare.shen.repository.PrescriptionItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ReportService {

    @Autowired
    private InvoiceRepository invoiceRepo;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private PrescriptionItemRepository prescriptionItemRepo;

    public Map<String, Object> getDashboardData(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        Map<String, Object> response = new HashMap<>();

        // Convert LocalDate to LocalDateTime for DB queries
        java.time.LocalDateTime start = startDate.atStartOfDay();
        java.time.LocalDateTime end = endDate.atTime(java.time.LocalTime.MAX);

        // Determine grouping mode: Daily if <= 31 days, Monthly otherwise
        long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        boolean isDaily = daysDiff <= 31;
        response.put("viewType", isDaily ? "DAILY" : "MONTHLY");

        // 1. Revenue Stats
        BigDecimal totalRevenueInRange = invoiceRepo.findTotalRevenueInRange(start, end);
        response.put("totalRevenue", totalRevenueInRange != null ? totalRevenueInRange : BigDecimal.ZERO);

        List<String> chartLabels = new ArrayList<>();
        List<BigDecimal> revenueData = new ArrayList<>();
        List<Long> customerData = new ArrayList<>();

        if (isDaily) {
            // Daily Logic
            List<Object[]> dailyRev = invoiceRepo.findDailyRevenue(start, end);
            List<Object[]> dailyCust = customerRepo.findDailyNewCustomers(start, end);

            // Map data to Map<DateString, Value>
            Map<String, BigDecimal> revMap = new HashMap<>();
            for (Object[] row : dailyRev) {
                revMap.put(row[0].toString(), (BigDecimal) row[1]);
            }
            Map<String, Long> custMap = new HashMap<>();
            for (Object[] row : dailyCust) {
                custMap.put(row[0].toString(), (Long) row[1]);
            }

            // Fill all dates in range
            java.time.LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                String dateStr = current.toString();
                chartLabels.add(java.time.format.DateTimeFormatter.ofPattern("dd/MM").format(current));
                revenueData.add(revMap.getOrDefault(dateStr, BigDecimal.ZERO));
                customerData.add(custMap.getOrDefault(dateStr, 0L));
                current = current.plusDays(1);
            }

        } else {
            // Monthly Logic
            List<Object[]> monthlyRev = invoiceRepo.findMonthlyRevenueRange(start, end); // [Year, Month, Sum]
            List<Object[]> monthlyCust = customerRepo.findMonthlyNewCustomersRange(start, end); // [Year, Month, Count]

            Map<String, BigDecimal> revMap = new HashMap<>();
            for (Object[] row : monthlyRev) {
                String key = row[0] + "-" + row[1];
                revMap.put(key, (BigDecimal) row[2]);
            }
            Map<String, Long> custMap = new HashMap<>();
            for (Object[] row : monthlyCust) {
                String key = row[0] + "-" + row[1];
                custMap.put(key, (Long) row[2]);
            }

            java.time.LocalDate current = startDate.withDayOfMonth(1);
            while (!current.isAfter(endDate)) {
                String key = current.getYear() + "-" + current.getMonthValue();
                chartLabels.add(current.getMonth().toString().substring(0, 3) + " " + current.getYear());
                revenueData.add(revMap.getOrDefault(key, BigDecimal.ZERO));
                customerData.add(custMap.getOrDefault(key, 0L));
                current = current.plusMonths(1);
            }
        }

        response.put("chartLabels", chartLabels);
        response.put("revenueData", revenueData);
        response.put("customerData", customerData);

        // 2. Total Active Customers (All Time) - Keep as KPI
        long totalCustomers = customerRepo.countActiveCustomers();
        response.put("totalCustomers", totalCustomers);

        // 3. Top Medicines in Range
        List<Object[]> topMedsRaw = prescriptionItemRepo.findTopMedicinesInRange(start, end, PageRequest.of(0, 5));
        List<Map<String, Object>> topMedicines = new ArrayList<>();
        for (Object[] row : topMedsRaw) {
            Medicine med = (Medicine) row[0];
            Long qty = (Long) row[1];
            Map<String, Object> map = new HashMap<>();
            map.put("name", med.getMedicineName());
            map.put("unit", med.getUnitBox());
            map.put("quantity", qty);
            topMedicines.add(map);
        }
        response.put("topMedicines", topMedicines);

        return response;
    }
}
