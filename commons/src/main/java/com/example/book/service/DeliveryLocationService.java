package com.example.book.service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.book.domain.DeliveryLocation;
import com.example.book.repository.DeliveryLocationRepository;

@Service
public class DeliveryLocationService {

    private final DeliveryLocationRepository locationRepository;
    private final DataFormatter dataFormatter = new DataFormatter();

    public DeliveryLocationService(DeliveryLocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<DeliveryLocation> findActiveLocations() {
        return locationRepository.findByActiveTrueOrderByRegionAscCityAscTownshipAsc();
    }

    @Transactional(readOnly = true)
    public List<DeliveryLocation> findAllLocations() {
        return locationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<DeliveryLocation> findAllLocations(Pageable pageable) {
        return locationRepository.findAll(pageable);
    }

    @Transactional
    public int importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Location file is required.");
        }

        String name = file.getOriginalFilename();
        if (name == null) {
            throw new IllegalArgumentException("Location file name is missing.");
        }

        String lowerName = name.toLowerCase();
        if (lowerName.endsWith(".csv")) {
            return importCsv(file);
        }
        if (lowerName.endsWith(".xlsx")) {
            return importXlsx(file);
        }
        throw new IllegalArgumentException("Only .csv and .xlsx files are supported.");
    }

    private int importCsv(MultipartFile file) {
        int imported = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV file is empty.");
            }

            Map<String, Integer> headers = getHeaderIndexes(parseCsvLine(headerLine));
            validateRequiredHeaders(headers);

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> values = parseCsvLine(line);
                imported += saveLocation(
                        valueAt(values, headers.get("region")),
                        valueAt(values, headers.get("city")),
                        valueAt(values, headers.get("township")),
                        valueAt(values, headers.get("postalCode")),
                        "Myanmar"
                );
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not read CSV file: " + ex.getMessage(), ex);
        }
        return imported;
    }

    private int importXlsx(MultipartFile file) {
        int imported = 0;
        try (InputStream input = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(input)) {

            if (workbook.getNumberOfSheets() == 0) {
                throw new IllegalArgumentException("Excel workbook has no sheet.");
            }

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Excel header row is missing.");
            }

            List<String> headers = new ArrayList<>();
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                headers.add(getText(headerRow, i));
            }

            Map<String, Integer> indexes = getHeaderIndexes(headers);
            validateRequiredHeaders(indexes);

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                imported += saveLocation(
                        getText(row, indexes.get("region")),
                        getText(row, indexes.get("city")),
                        getText(row, indexes.get("township")),
                        getText(row, indexes.get("postalCode")),
                        indexes.containsKey("country")
                                ? getText(row, indexes.get("country"))
                                : "Myanmar"
                );
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not read Excel file: " + ex.getMessage(), ex);
        }
        return imported;
    }

    private int saveLocation(String region, String city, String township,
                             String postalCode, String country) {
        region = trimOrEmpty(region);
        city = trimOrEmpty(city);
        township = trimOrEmpty(township);
        postalCode = trimOrEmpty(postalCode);
        country = trimOrEmpty(country);
        if (country.isBlank()) country = "Myanmar";
        if (region.isBlank() || city.isBlank()) return 0;

        if (!locationRepository.existsByCountryAndRegionAndCityAndPostalCode(
                country, region, city, postalCode)) {
            DeliveryLocation location = new DeliveryLocation();
            location.setRegion(region);
            location.setCity(city);
            location.setTownship(township);
            location.setPostalCode(postalCode);
            location.setCountry(country);
            location.setActive(true);
            locationRepository.save(location);
            return 1;
        }
        return 0;
    }

    private Map<String, Integer> getHeaderIndexes(List<String> headers) {
        Map<String, Integer> indexes = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            String header = normalizeHeader(headers.get(i));
            if (header.contains("region")) indexes.put("region", i);
            else if (header.contains("town") || header.contains("township") || header.contains("city")) indexes.put("city", i);
            else if (header.contains("quarter") || header.contains("village") || header.contains("tract")) indexes.put("township", i);
            else if (header.contains("postal") || header.contains("postcode") || header.contains("zipcode")) indexes.put("postalCode", i);
            else if (header.contains("country")) indexes.put("country", i);
        }
        return indexes;
    }

    private void validateRequiredHeaders(Map<String, Integer> headers) {
        if (!headers.containsKey("region")
                || !headers.containsKey("city")
                || !headers.containsKey("township")
                || !headers.containsKey("postalCode")) {
            throw new IllegalArgumentException(
                    "Required columns: Region, Town / Township, Quarter / Village Tract, PostalCode");
        }
    }

    private String normalizeHeader(String value) {
        return trimOrEmpty(value).toLowerCase()
                .replace("\uFEFF", "")
                .replace(" ", "")
                .replace("/", "")
                .replace("-", "")
                .replace("_", "");
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String valueAt(List<String> values, Integer index) {
        if (index == null || index < 0 || index >= values.size()) return "";
        return values.get(index);
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                values.add(value.toString().trim());
                value.setLength(0);
            } else {
                value.append(ch);
            }
        }
        values.add(value.toString().trim());
        return values;
    }

    private String getText(Row row, int index) {
        if (row.getCell(index) == null) return "";
        return switch (row.getCell(index).getCellType()) {
            case STRING -> row.getCell(index).getStringCellValue().trim();
            case NUMERIC -> dataFormatter.formatCellValue(row.getCell(index)).trim();
            default -> "";
        };
    }
}
