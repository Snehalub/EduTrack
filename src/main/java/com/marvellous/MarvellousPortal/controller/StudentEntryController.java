package com.marvellous.MarvellousPortal.controller;

import com.marvellous.MarvellousPortal.Entity.StudentEntry;
import com.marvellous.MarvellousPortal.service.BatchEntryService;
import com.marvellous.MarvellousPortal.service.StudentEntryService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/students")
public class StudentEntryController
{
    @Autowired
    private StudentEntryService studentEntryService;

    @Autowired
    private BatchEntryService batchEntryService;

    @GetMapping
    public ResponseEntity<?> getAll()
    {
        List<StudentEntry> alldata = studentEntryService.getAll();
        return new ResponseEntity<>(alldata != null ? alldata : Collections.emptyList(), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createEntry(@RequestBody StudentEntry myentry)
    {
        String error = validateCreateFields(myentry);
        if(error != null)
        {
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        if(batchEntryService.findById(myentry.getBatchId()).isEmpty())
        {
            return new ResponseEntity<>("Batch not found for id: " + myentry.getBatchId(), HttpStatus.NOT_FOUND);
        }

        studentEntryService.saveEntry(myentry);
        return new ResponseEntity<>(myentry, HttpStatus.CREATED);
    }

    @GetMapping("/id/{myid}")
    public ResponseEntity<?> getStudentEntryById(@PathVariable ObjectId myid)
    {
        Optional<StudentEntry> studentEntry = studentEntryService.findById(myid);
        if(studentEntry.isPresent())
        {
            return new ResponseEntity<>(studentEntry.get(), HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>("Student not found for id: " + myid, HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/id/{myid}")
    public ResponseEntity<?> deleteEntryById(@PathVariable ObjectId myid)
    {
        Optional<StudentEntry> studentEntry = studentEntryService.findById(myid);
        if(studentEntry.isPresent())
        {
            studentEntryService.deleteById(myid);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        else
        {
            return new ResponseEntity<>("Student not found for id: " + myid, HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/id/{myid}")
    public ResponseEntity<?> updateEntryById(@PathVariable ObjectId myid, @RequestBody StudentEntry myentry)
    {
        StudentEntry old = studentEntryService.findById(myid).orElse(null);
        if(old == null)
        {
            return new ResponseEntity<>("Student not found for id: " + myid, HttpStatus.NOT_FOUND);
        }

        String error = validatePartialFields(myentry);
        if(error != null)
        {
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        if(myentry.getBatchId() != null)
        {
            if(batchEntryService.findById(myentry.getBatchId()).isEmpty())
            {
                return new ResponseEntity<>("Batch not found for id: " + myentry.getBatchId(), HttpStatus.NOT_FOUND);
            }
            old.setBatchId(myentry.getBatchId());
        }

        if(myentry.getName() != null)
        {
            old.setName(myentry.getName());
        }
        if(myentry.getEmail() != null)
        {
            old.setEmail(myentry.getEmail());
        }
        if(myentry.getPhone() != null)
        {
            old.setPhone(myentry.getPhone());
        }

        studentEntryService.saveEntry(old);
        return new ResponseEntity<>(old, HttpStatus.OK);
    }

    private String validateCreateFields(StudentEntry entry)
    {
        if(entry == null)
        {
            return "Request body is required";
        }
        if(isBlank(entry.getName()))
        {
            return "Student name is required";
        }
        if(isBlank(entry.getEmail()))
        {
            return "Student email is required";
        }
        if(isBlank(entry.getPhone()))
        {
            return "Student phone is required";
        }
        if(entry.getBatchId() == null)
        {
            return "batchId is required";
        }
        return null;
    }

    private String validatePartialFields(StudentEntry entry)
    {
        if(entry == null)
        {
            return "Request body is required";
        }
        if(entry.getName() != null && entry.getName().isBlank())
        {
            return "Student name cannot be blank";
        }
        if(entry.getEmail() != null && entry.getEmail().isBlank())
        {
            return "Student email cannot be blank";
        }
        if(entry.getPhone() != null && entry.getPhone().isBlank())
        {
            return "Student phone cannot be blank";
        }
        return null;
    }

    private boolean isBlank(String value)
    {
        return value == null || value.isBlank();
    }
}
