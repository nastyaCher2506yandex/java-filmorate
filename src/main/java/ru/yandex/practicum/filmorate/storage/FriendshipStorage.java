package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;

public interface FriendshipStorage {

    public void addFriend(long idUser, long idFriend);

    public void removeFriend(long idUser, long idFriend);

    public Collection<User> findListFriendsUser(long idUser);

    public Collection<User> findCommonFriends(long idUser, long idOtherUser);
}
