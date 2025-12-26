package com.example.myProject.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.myProject.entity.MeetingRoom;

@Repository
public interface RoomsRepository extends JpaRepository<MeetingRoom, Long> {
     List<MeetingRoom> findByOrderByCostAsc(Pageable pageable);
     List<MeetingRoom> findAll();
     List<MeetingRoom> findByName(String name);
     void deleteById(Long id);
}
