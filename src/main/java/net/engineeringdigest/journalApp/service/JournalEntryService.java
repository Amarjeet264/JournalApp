package net.engineeringdigest.journalApp.service;


import lombok.extern.slf4j.Slf4j;
import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.JournalEntryRepository;
import net.engineeringdigest.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class JournalEntryService {
    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName) {
          try{
              User user = userService.findByUsername(userName);
              journalEntry.setDate(LocalDateTime.now());
              JournalEntry saved = journalEntryRepository.save(journalEntry);
              user.getJournalEntries().add(saved);
              userService.saveUser(user);
          }
          catch(Exception e){
              log.error("Exception",e);
              throw new RuntimeException(e.getMessage());
          }
    }

    public void saveEntry(JournalEntry journalEntry) {
        journalEntryRepository.save(journalEntry);
    }

    public List<JournalEntry> getAll() {
        return journalEntryRepository.findAll();
    }

    public Optional<JournalEntry> findById(ObjectId id) {
        return journalEntryRepository.findById(id);
    }
    @Transactional
    public boolean deleteById(ObjectId id, String userName) {
        try {
            User user = userService.findByUsername(userName);
            boolean removed = user.getJournalEntries().removeIf(j -> j.getId().equals(id));
            if (removed) {
                journalEntryRepository.deleteById(id);

                userRepository.save(user);
                return true;
            }
            return false;
        }
        catch(Exception e){
            System.out.println(e);
            throw new RuntimeException("An error occured while trying to delete the journal entry",e);
        }
    }
}
