package com.journalApp.controllers;

import com.journalApp.entity.JournalEntry;
import com.journalApp.entity.User;
import com.journalApp.service.JournalEntryService;
import com.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/journal")
public class JournalControllerV2 {

    @Autowired
    JournalEntryService journalEntryService;

    @Autowired
    UserService userService;

    @GetMapping("/{userName}")
    public ResponseEntity<?> getAllJournalEntriesOfUser(@PathVariable String userName) {
        User user = userService.findByUserName(userName);
        List<JournalEntry> journalEntries = user.getJournalEntries();
        if (journalEntries.isEmpty() && journalEntries != null) {
            return new ResponseEntity(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity(journalEntries, HttpStatus.OK);
    }

    @PostMapping("/{userName}")
    public ResponseEntity<?> createEntry(@RequestBody JournalEntry journalEntry, @PathVariable String userName) {
        try {
            journalEntryService.saveEntry(journalEntry, userName);
            return new ResponseEntity(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping("/{userName}/{id}")
    public ResponseEntity<?> getById(@PathVariable ObjectId id, @PathVariable String userName) {
        Optional<JournalEntry> foundEntry = journalEntryService.getById(id);
        if (foundEntry.isPresent()) {
            return new ResponseEntity<>(foundEntry.get(), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/{userName}/{id}")
    public ResponseEntity findAndUpdate(@PathVariable ObjectId id, @RequestBody JournalEntry newEntry, @PathVariable String userName) {
        try {
            JournalEntry foundjournalEntry = journalEntryService.getById(id).orElse(null);
            if (foundjournalEntry != null) {
                foundjournalEntry.setTitle(!newEntry.getTitle().isEmpty() ? newEntry.getTitle() : foundjournalEntry.getTitle());
                foundjournalEntry.setContent(!newEntry.getContent().isEmpty() ? newEntry.getContent() : foundjournalEntry.getContent());
            }
            journalEntryService.saveEntry(foundjournalEntry);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{userName}/{id}")
    public ResponseEntity delete(@PathVariable ObjectId id, @PathVariable String userName) {
        journalEntryService.deleteById(id, userName);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
