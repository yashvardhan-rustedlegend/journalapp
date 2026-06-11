package net.edigest.journalapp.service;


import lombok.extern.slf4j.Slf4j;
import net.edigest.journalapp.entity.JournalEntry;
import net.edigest.journalapp.entity.User;
import net.edigest.journalapp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;
    @Autowired
    private UserService userService;

    //private static final Logger logger = LoggerFactory.getLogger(JournalEntryService.class);

    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName) {
        try{
            User user = userService.findByUserName(userName);
            journalEntry.setDate(LocalDate.now());
            JournalEntry saved = journalEntryRepository.save(journalEntry);
            user.getJournalEntryList().add(saved);
            userService.saveUser(user);
        }catch(Exception e){
            log.error("Error saving journal entry for user {}: {}", userName, e.getMessage());
            throw new RuntimeException(e);
        }

    }

    public List<JournalEntry> findAll() {
        return journalEntryRepository.findAll();
    }

    public Optional<JournalEntry> findById(ObjectId myId) {
        return journalEntryRepository.findById(myId);
    }

    @Transactional
    public boolean deleteById(ObjectId myId, String userName) {
        boolean removed = false;
        try{
            User user = userService.findByUserName(userName);
            removed = user.getJournalEntryList().removeIf(x->x.getId().equals(myId));
            userService.saveUser(user);
            if(removed){
                journalEntryRepository.deleteById(myId);
            }
        }catch(Exception e){
            throw new RuntimeException("An error occurred while deleting");
        }
        return removed;
    }

    public void saveEntry(JournalEntry old) {
        journalEntryRepository.save(old);
    }
}
