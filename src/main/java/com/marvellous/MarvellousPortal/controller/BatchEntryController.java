package com.marvellous.MarvellousPortal.controller;

import com.marvellous.MarvellousPortal.Entity.BatchEntry;
import com.marvellous.MarvellousPortal.service.BatchEntryService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/batches")
public class BatchEntryController
{
    @Autowired
    private BatchEntryService batchEntryService;

    @GetMapping
    public ResponseEntity<?> getAll()
    {
        List <BatchEntry> alldata = batchEntryService.getAll();
        return new ResponseEntity<>(alldata != null ? alldata : Collections.emptyList(), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<BatchEntry> createEntry(@RequestBody BatchEntry myentry)
    {
        try
        {
            batchEntryService.saveEntry(myentry);
            return  new ResponseEntity<BatchEntry>(myentry, HttpStatus.CREATED);
        }
        catch (Exception e)
        {
            return  new ResponseEntity<BatchEntry>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/id/{myid}")
    public ResponseEntity<BatchEntry> getBatchEntryById(@PathVariable ObjectId myid)
    {
        //return  batchEntryService.findById(myid).orElse(null);
        Optional<BatchEntry> batchEntry = batchEntryService.findById(myid);
        if(batchEntry.isPresent())
        {
            return  new ResponseEntity<BatchEntry>(batchEntry.get(), HttpStatus.OK);
        }
        else
        {
            return  new ResponseEntity<BatchEntry>(HttpStatus.NOT_FOUND);
        }

    }

    @DeleteMapping("/id/{myid}")
    public ResponseEntity<?> deleteEntryById(@PathVariable ObjectId myid)
    {
        Optional<BatchEntry> batchEntry = batchEntryService.findById(myid);
        if(batchEntry.isPresent())
        {
            batchEntryService.deleteById(myid);
            return  new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        else
        {
            return  new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/id/{myid}")
    public ResponseEntity<?> updateEntryById(@PathVariable ObjectId myid, @RequestBody BatchEntry myentry)
    {
        BatchEntry old = batchEntryService.findById(myid).orElse(null);
        if(old != null)
        {
            if(myentry.getName() != null)
            {
                old.setName(myentry.getName());
            }
            if(myentry.getFees() != null)
            {
                old.setFees(myentry.getFees());
            }
            batchEntryService.saveEntry(old);
            return new ResponseEntity<>(old,HttpStatus.OK);
        }
        else
        {
            return  new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
