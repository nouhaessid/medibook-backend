package com.nouha.medibook.slot;

import org.springframework.stereotype.Service;

@Service
public class SlotMapper {

    public SlotResponse toSlotResponse(Slot slot) {
        return new SlotResponse(slot.getId(), slot.getStartAt(), slot.getEndAt());
    }
}