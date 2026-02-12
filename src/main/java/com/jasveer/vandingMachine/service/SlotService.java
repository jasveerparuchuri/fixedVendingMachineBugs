package com.jasveer.vandingMachine.service;


import com.jasveer.vandingMachine.dto.SlotDtos;
import com.jasveer.vandingMachine.entity.Slot;
import com.jasveer.vandingMachine.exception.BadRequestException;
import com.jasveer.vandingMachine.exception.ConflictException;
import com.jasveer.vandingMachine.exception.NotFoundException;
import com.jasveer.vandingMachine.repo.SlotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SlotService {

    private final SlotRepository slotRepository;

    @Value("${vending.max-slots:10}")
    private int maxSlots;

    public SlotService(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    @Transactional
    public Slot createSlot(SlotDtos.SlotCreateRequest req) {
        if (slotRepository.count() >= maxSlots) throw new BadRequestException("Slot limit reached");
        if (slotRepository.existsByCode(req.code())) throw new ConflictException("Slot code already exists");

        Slot s = new Slot();
        s.setCode(req.code());
        s.setCapacity(req.capacity());
        s.setCurrentItemCount(0);
        return slotRepository.save(s);
    }
    public List<Slot> listSlotsFullView() {
        return slotRepository.findAllWithItems();
    }


    public List<Slot> listSlots() {
        return slotRepository.findAll();
    }

    @Transactional
    public void deleteSlot(Long slotId) {
        Slot s = slotRepository.findById(slotId)
                .orElseThrow(() -> new NotFoundException("Slot not found"));

        if (!s.getItems().isEmpty()) {
            throw new BadRequestException("Cannot delete slot. It still contains items.");
        }

        slotRepository.delete(s);
    }


    public Slot getSlot(Long slotId) {
        return slotRepository.findById(slotId).orElseThrow(() -> new NotFoundException("Slot not found"));
    }
}
