package com.repairdesk.api.mapper;

import com.repairdesk.api.dto.DeviceDTO;
import com.repairdesk.api.entity.Device;
import org.springframework.stereotype.Component;

@Component
public class DeviceMapper {

    public DeviceDTO toDTO(Device device) {
        return new DeviceDTO(
                device.getId(),
                device.getManufacturer(),
                device.getModel(),
                device.getDeviceType(),
                device.getSerialNumber(),
                device.getCustomer().getId(),
                device.isActive()
        );
    }

    public Device toEntity(DeviceDTO deviceDTO) {
        Device device = new Device();

        device.setId(deviceDTO.getId());
        device.setManufacturer(deviceDTO.getManufacturer());
        device.setModel(deviceDTO.getModel());
        device.setDeviceType(deviceDTO.getDeviceType());
        device.setSerialNumber(deviceDTO.getSerialNumber());
        device.setActive(deviceDTO.isActive());

        return device;
    }
}