package com.marvellous.MarvellousPortal.service;

import com.marvellous.MarvellousPortal.Entity.StudentEntry;
import com.marvellous.MarvellousPortal.Repository.StudentEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class StudentEntryService
{
    @Autowired
    private StudentEntryRepository studentEntryRepository;

    // C : Create
    // POST
    public void saveEntry(StudentEntry studentEntry)
    {
        studentEntryRepository.save(studentEntry);
    }

    // R : Read
    // GET
    public List<StudentEntry> getAll()
    {
        return studentEntryRepository.findAll();
    }

    // R : Read
    // GET
    public Optional<StudentEntry> findById(ObjectId id)
    {
        return studentEntryRepository.findById(id);
    }

    // D : Delete
    // DELETE
    public void deleteById(ObjectId id)
    {
        studentEntryRepository.deleteById(id);
    }
}
