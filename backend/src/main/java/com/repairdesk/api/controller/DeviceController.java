package com.repairdesk.api.controller;

import com.repairdesk.api.dto.DeviceDTO;
import com.repairdesk.api.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin(origins = "http://localhost:4200")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public List<DeviceDTO> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceDTO> getDeviceById(@PathVariable Long id) {
        return deviceService.getDeviceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DeviceDTO createDevice(@RequestBody DeviceDTO deviceDTO) {
        return deviceService.saveDevice(deviceDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeviceDTO> updateDevice(
            @PathVariable Long id,
            @RequestBody DeviceDTO deviceDTO) {

        return deviceService.getDeviceById(id)
                .map(existingDevice -> {
                    deviceDTO.setId(id);
                    return ResponseEntity.ok(deviceService.saveDevice(deviceDTO));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/archive")
    public void archiveDevice(@PathVariable Long id) {
        deviceService.archiveDevice(id);
    }

    @PutMapping("/{id}/restore")
    public void restoreDevice(@PathVariable Long id) {
        deviceService.restoreDevice(id);
    }
}