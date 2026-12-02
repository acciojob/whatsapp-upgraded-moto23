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
        groupUserMap = new HashMap<>();
        groupMessageMap = new HashMap<>();
        senderMap = new HashMap<>();
        adminMap = new HashMap<>();
        userMobile = new HashSet<>();

        customGroupCount = 0;
        messageId = 0;
    }

    public HashMap<Group, List<User>> getGroupUserMap() {
        return groupUserMap;
    }

    public HashMap<Group, List<Message>> getGroupMessageMap() {
        return groupMessageMap;
    }

    public HashMap<Message, User> getSenderMap() {
        return senderMap;
    }

    public HashMap<Group, User> getAdminMap() {
        return adminMap;
    }

    public HashSet<String> getUserMobile() {
        return userMobile;
    }

    // Generate sequential group numbers
    public int incrementGroupCount() {
        return ++customGroupCount;
    }

    // Generate sequential message IDs
    public int incrementMessageId() {
        return ++messageId;
    }

    // Preserve the existing repository method contracts
    public String createUser(String name, String mobile)
            throws Exception {
        return new WhatsappService(this).createUser(name, mobile);
    }

    public Group createGroup(List<User> users) {
        return new WhatsappService(this).createGroup(users);
    }

    public int createMessage(String content) {
        return new WhatsappService(this).createMessage(content);
    }

    public int sendMessage(Message message, User sender,
                           Group group) throws Exception {
        return new WhatsappService(this)
                .sendMessage(message, sender, group);
    }

    public String changeAdmin(User approver, User user,
                              Group group) throws Exception {
        return new WhatsappService(this)
                .changeAdmin(approver, user, group);
    }

    public int removeUser(User user) throws Exception {
        return new WhatsappService(this).removeUser(user);
    }

    public String findMessage(Date start, Date end, int K)
            throws Exception {
        return new WhatsappService(this)
                .findMessage(start, end, K);
    }
}