package com.driver;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class WhatsappService {

    WhatsappRepository whatsappRepository;

    public WhatsappService() {
        whatsappRepository = new WhatsappRepository();
    }

    // Reuse the same repository to maintain shared state
    public WhatsappService(WhatsappRepository repository) {
        this.whatsappRepository = repository;
    }

    // 1. Create User
    public String createUser(String name, String mobile)
            throws Exception {

        // Prevent duplicate registration using mobile number
        if (whatsappRepository.getUserMobile().contains(mobile)) {
            throw new Exception("User already exists");
        }

        whatsappRepository.getUserMobile().add(mobile);

        return "SUCCESS";
    }

    // 2. Create Group
    public Group createGroup(List<User> users) {

        String groupName;

        // Two users represent a personal chat
        if (users.size() == 2) {
            groupName = users.get(1).getName();
        } else {
            groupName = "Group "
                    + whatsappRepository.incrementGroupCount();
        }

        Group group = new Group(groupName, users.size());

        // Store participants and initialize message history
        whatsappRepository.getGroupUserMap()
                .put(group, new ArrayList<>(users));

        whatsappRepository.getGroupMessageMap()
                .put(group, new ArrayList<>());

        // First participant becomes the administrator
        whatsappRepository.getAdminMap()
                .put(group, users.get(0));

        return group;
    }

    // 3. Create Message
    public int createMessage(String content) {

        // Every created message receives a unique sequential ID
        int id = whatsappRepository.incrementMessageId();

        return id;
    }

    // 4. Send Message
    public int sendMessage(Message message, User sender,
                           Group group) throws Exception {

        // Validate whether the group exists
        if (!whatsappRepository.getGroupUserMap()
                .containsKey(group)) {
            throw new Exception("Group does not exist");
        }

        List<User> users = whatsappRepository
                .getGroupUserMap().get(group);

        // Only existing group participants can send messages
        if (!users.contains(sender)) {
            throw new Exception(
                    "You are not allowed to send message");
        }

        List<Message> messages = whatsappRepository
                .getGroupMessageMap().get(group);

        messages.add(message);

        // Maintain the association between message and sender
        whatsappRepository.getSenderMap()
                .put(message, sender);

        return messages.size();
    }

    // 5. Change Admin
    public String changeAdmin(User approver, User user,
                              Group group) throws Exception {

        if (!whatsappRepository.getGroupUserMap()
                .containsKey(group)) {
            throw new Exception("Group does not exist");
        }

        User currentAdmin = whatsappRepository
                .getAdminMap().get(group);

        // Only the current admin can transfer admin rights
        if (!currentAdmin.equals(approver)) {
            throw new Exception(
                    "Approver does not have rights");
        }

        // New admin must be an existing participant
        if (!whatsappRepository.getGroupUserMap()
                .get(group).contains(user)) {
            throw new Exception("User is not a participant");
        }

        whatsappRepository.getAdminMap().put(group, user);

        return "SUCCESS";
    }

    // 6. Remove User
    public int removeUser(User user) throws Exception {

        Group targetGroup = null;

        // Locate the group containing the user
        for (Group group :
                whatsappRepository.getGroupUserMap().keySet()) {

            if (whatsappRepository.getGroupUserMap()
                    .get(group).contains(user)) {
                targetGroup = group;
                break;
            }
        }

        if (targetGroup == null) {
            throw new Exception("User not found");
        }

        // The administrator cannot be removed
        if (whatsappRepository.getAdminMap()
                .get(targetGroup).equals(user)) {
            throw new Exception("Cannot remove admin");
        }

        List<User> users = whatsappRepository
                .getGroupUserMap().get(targetGroup);

        users.remove(user);

        targetGroup.setNumberOfParticipants(users.size());

        // Remove every message sent by this user
        for (List<Message> messages :
                whatsappRepository.getGroupMessageMap().values()) {

            messages.removeIf(message ->
                    user.equals(whatsappRepository
                            .getSenderMap().get(message)));
        }

        // Remove corresponding sender records
        whatsappRepository.getSenderMap()
                .entrySet().removeIf(entry ->
                        user.equals(entry.getValue()));

        int updatedUsers = users.size();

        int updatedGroupMessages = whatsappRepository
                .getGroupMessageMap().get(targetGroup).size();

        int updatedOverallMessages = whatsappRepository
                .getSenderMap().size();

        // Return the sum required by the existing controller contract
        return updatedUsers
                + updatedGroupMessages
                + updatedOverallMessages;
    }

    // 7. Find Message - Bonus
    public String findMessage(Date start, Date end, int K)
            throws Exception {

        List<Message> matchingMessages = new ArrayList<>();

        // Select messages strictly between the given dates
        for (Message message :
                whatsappRepository.getSenderMap().keySet()) {

            Date timestamp = message.getTimestamp();

            if (timestamp != null
                    && timestamp.after(start)
                    && timestamp.before(end)) {

                matchingMessages.add(message);
            }
        }

        // Sort messages from newest to oldest
        matchingMessages.sort(
                Comparator.comparing(Message::getTimestamp)
                        .reversed()
                        .thenComparing(
                                Comparator.comparingInt(
                                        Message::getId)
                                        .reversed()
                        )
        );

        if (K <= 0 || K > matchingMessages.size()) {
            throw new Exception(
                    "K is greater than the number of messages");
        }

        return matchingMessages.get(K - 1).getContent();
    }
}