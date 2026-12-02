package com.driver;

import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
public class WhatsappRepository {

    private HashMap<Group, List<User>> groupUserMap;
    private HashMap<Group, List<Message>> groupMessageMap;
    private HashMap<Message, User> senderMap;
    private HashMap<Group, User> adminMap;
    private HashSet<String> userMobile;

    private int customGroupCount;
    private int messageId;

    public WhatsappRepository() {
        this.groupMessageMap = new HashMap<>();
        this.groupUserMap = new HashMap<>();
        this.senderMap = new HashMap<>();
        this.adminMap = new HashMap<>();
        this.userMobile = new HashSet<>();
        this.customGroupCount = 0;
        this.messageId = 0;
    }

    // 1. Create user
    public String createUser(String name, String mobile)
            throws Exception {

        // Use HashSet to prevent duplicate mobile numbers
        if (userMobile.contains(mobile)) {
            throw new Exception("User already exists");
        }

        userMobile.add(mobile);

        return "SUCCESS";
    }

    // 2. Create group
    public Group createGroup(List<User> users) {

        String groupName;

        // Two participants represent a personal chat
        if (users.size() == 2) {
            groupName = users.get(1).getName();
        } else {
            // Increment counter only for actual groups
            groupName = "Group " + (++customGroupCount);
        }

        Group group = new Group(groupName, users.size());

        // Maintain members, messages and admin separately
        groupUserMap.put(group, new ArrayList<>(users));
        groupMessageMap.put(group, new ArrayList<>());
        adminMap.put(group, users.get(0));

        return group;
    }

    // 3. Create message
    public int createMessage(String content) {

        // Generate sequential message IDs starting from 1
        return ++messageId;
    }

    // 4. Send message
    public int sendMessage(Message message, User sender,
                           Group group) throws Exception {

        // First check whether the group exists
        if (!groupUserMap.containsKey(group)) {
            throw new Exception("Group does not exist");
        }

        // Only group participants can send messages
        if (!groupUserMap.get(group).contains(sender)) {
            throw new Exception(
                "You are not allowed to send message"
            );
        }

        // Store message and its sender association
        groupMessageMap.get(group).add(message);
        senderMap.put(message, sender);

        return groupMessageMap.get(group).size();
    }

    // 5. Change admin
    public String changeAdmin(User approver, User user,
                              Group group) throws Exception {

        if (!groupUserMap.containsKey(group)) {
            throw new Exception("Group does not exist");
        }

        // Only the current admin can transfer admin rights
        if (!adminMap.get(group).equals(approver)) {
            throw new Exception(
                "Approver does not have rights"
            );
        }

        // The new admin must already belong to the group
        if (!groupUserMap.get(group).contains(user)) {
            throw new Exception("User is not a participant");
        }

        adminMap.put(group, user);

        return "SUCCESS";
    }

    // 6. Remove user
    public int removeUser(User user) throws Exception {

        Group targetGroup = null;

        // Find the group containing this user
        for (Group group : groupUserMap.keySet()) {

            if (groupUserMap.get(group).contains(user)) {
                targetGroup = group;
                break;
            }
        }

        if (targetGroup == null) {
            throw new Exception("User not found");
        }

        // Prevent removal of the current admin
        if (adminMap.get(targetGroup).equals(user)) {
            throw new Exception("Cannot remove admin");
        }

        // Remove the user and update participant count
        List<User> users = groupUserMap.get(targetGroup);
        users.remove(user);

        targetGroup.setNumberOfParticipants(users.size());

        // Remove all messages belonging to this user
        for (List<Message> messages : groupMessageMap.values()) {

            messages.removeIf(
                message -> user.equals(senderMap.get(message))
            );
        }

        // Remove sender associations from overall storage
        senderMap.entrySet().removeIf(
            entry -> user.equals(entry.getValue())
        );

        // Return the required sum of updated counts
        return users.size()
                + groupMessageMap.get(targetGroup).size()
                + senderMap.size();
    }

    // 7. Find message - bonus functionality
    public String findMessage(Date start, Date end, int K)
            throws Exception {

        List<Message> matchingMessages = new ArrayList<>();

        // Collect messages strictly between both dates
        for (Message message : senderMap.keySet()) {

            Date timestamp = message.getTimestamp();

            if (timestamp != null
                    && timestamp.after(start)
                    && timestamp.before(end)) {

                matchingMessages.add(message);
            }
        }

        // Sort newest messages first
        matchingMessages.sort(
            Comparator.comparing(Message::getTimestamp)
                .reversed()
                .thenComparing(
                    Comparator.comparingInt(Message::getId)
                        .reversed()
                )
        );

        if (K <= 0 || K > matchingMessages.size()) {
            throw new Exception(
                "K is greater than the number of messages"
            );
        }

        return matchingMessages.get(K - 1).getContent();
    }
}