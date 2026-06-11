package net.edigest.journalapp.controller;

import net.edigest.journalapp.entity.JournalEntry;
import net.edigest.journalapp.entity.User;
import net.edigest.journalapp.service.JournalEntryService;
import net.edigest.journalapp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/journal")
public class JournalEntryController {

    @Autowired
    private JournalEntryService journalEntryService;
    @Autowired
    private UserService userService;

        @GetMapping
        public ResponseEntity<?> getAllJournalEntriesOfUser(){
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            User user = userService.findByUserName(userName);
            List<JournalEntry> list = user.getJournalEntryList();
            if(!list.isEmpty()) {
                return new ResponseEntity<>(list,HttpStatus.OK);
            }
            return new ResponseEntity<>(list,HttpStatus.NO_CONTENT);
        }

        @PostMapping
        public ResponseEntity<?> createEntry(@RequestBody JournalEntry journalEntry){
            try{
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String userName = authentication.getName();
                journalEntryService.saveEntry(journalEntry, userName);
                return new ResponseEntity<>(journalEntry,HttpStatus.OK);
            }catch(Exception e){
                    return new ResponseEntity<>(journalEntry,HttpStatus.BAD_REQUEST);
            }
        }

        @GetMapping("id/{myId}")
        public ResponseEntity<?> getById(@PathVariable ObjectId myId){
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            User user = userService.findByUserName(userName);
            List<JournalEntry> entry = user.getJournalEntryList().stream().filter(x->x.getId().equals(myId)).toList();
            if(!entry.isEmpty()) {
                Optional<JournalEntry> obj = journalEntryService.findById(myId);
                if(obj.isPresent()) {
                    return new ResponseEntity<>(obj,HttpStatus.OK);
                }
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        @DeleteMapping("id/{myId}")
        public ResponseEntity<?> deleteById(@PathVariable ObjectId myId){
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            boolean removed = journalEntryService.deleteById(myId, userName);
            if(removed){
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        @PutMapping("id/{myId}")
        public ResponseEntity<?> updateById(@PathVariable ObjectId myId, @RequestBody JournalEntry newEntry){
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();
            User user = userService.findByUserName(userName);
            List<JournalEntry> entry = user.getJournalEntryList().stream().filter(x->x.getId().equals(myId)).toList();
            if(!entry.isEmpty()) {
                Optional<JournalEntry> journalEntry = journalEntryService.findById(myId);
                if(journalEntry.isPresent()) {
                    JournalEntry old = journalEntry.get();
                    if (old!= null){
                        if(newEntry.getContent()!=null && !newEntry.getContent().isEmpty()){
                            old.setContent(newEntry.getContent());
                        }
                        if(newEntry.getTitle()!=null && !newEntry.getTitle().isEmpty())
                        {
                            old.setTitle(newEntry.getTitle());
                        }
                        journalEntryService.saveEntry(old);
                        return new ResponseEntity<>(old,HttpStatus.OK);

                    }
                }

            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
}
