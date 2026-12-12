package com.colive.service;
import com.colive.entities.*;
import com.colive.entities.ConnectionRequest.Status;
import com.colive.repository.ConnectionRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class ConnectionService {
    private final ConnectionRequestRepository requests;
    private final UserService users;
    private String pair(Long a,Long b) { return Math.min(a,b)+":"+Math.max(a,b); }
    @Transactional
    public void send(User sender,Long receiverId) {
        if (sender.getId().equals(receiverId)) throw new IllegalArgumentException("You cannot send yourself a request");
        User receiver=users.find(receiverId);
        if (requests.findByPairKey(pair(sender.getId(),receiverId)).isPresent())
            throw new IllegalArgumentException("A connection request already exists between you");
        ConnectionRequest request=new ConnectionRequest();
        request.setSender(sender); request.setReceiver(receiver); request.setPairKey(pair(sender.getId(),receiverId));
        requests.saveAndFlush(request);
    }
    @Transactional
    public void respond(Long id,User receiver,boolean accept) {
        ConnectionRequest request=requests.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!request.getReceiver().getId().equals(receiver.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the receiver can respond");
        if (request.getStatus()!=Status.PENDING) throw new IllegalArgumentException("This request has already been answered");
        request.setStatus(accept ? Status.ACCEPTED : Status.REJECTED);
    }
    public boolean accepted(Long a,Long b) {
        return requests.findByPairKey(pair(a,b)).map(r -> r.getStatus()==Status.ACCEPTED).orElse(false);
    }
    public record Contact(String name,String email,String phoneNumber) {
        public String getName(){return name;} public String getEmail(){return email;} public String getPhoneNumber(){return phoneNumber;}
    }
    public Contact contact(User current,Long otherId) {
        if (!accepted(current.getId(),otherId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Accept a connection request before sharing contacts");
        User other=users.find(otherId);
        return new Contact(other.getFullName(),other.getEmail(),other.getPhoneNumber());
    }
}
