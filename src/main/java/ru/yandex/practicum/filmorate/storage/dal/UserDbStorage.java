package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.Collection;
import java.util.Optional;

@Repository
public class UserDbStorage extends BaseRepository<User> implements UserStorage {

    public UserDbStorage(JdbcClient jdbcClient, RowMapper<User> mapper) {
        super(jdbcClient, mapper);
    }

    @Override
    public Collection<User> findAll() {
        String query = "SELECT * FROM users";
        return findMany(query);
    }

    @Override
    public int sizeUser() {
        return findAll().size();
    }

    @Override
    public Optional<User> findByIdUser(long userId) {
        String query = "SELECT * FROM users WHERE id = ?";
        return findOne(query,userId);
    }

    @Override
    public User addUser(User user) {
        String query = "INSERT INTO users (login,name,email,birthday) VALUES (?,?,?,?)";

        long id = insert(query,
                user.getLogin(),
                user.getName(),
                user.getEmail(),
                user.getBirthday());

        user.setId(id);
        return user;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String query = "SELECT * FROM users WHERE email = ?";

        return findOne(query, email);
    }

    @Override
    public User updateUser(User user) {
        String query = "UPDATE users SET login = ?, name = ?, email = ?, birthday = ? WHERE id = ?";

        update(query,
                user.getLogin(),
                user.getName(),
                user.getEmail(),
                user.getBirthday(),
                user.getId());
        return user;
    }

    @Override
    public Collection<User> findUserLikedFilm(long idFilm) {
        String query = "SELECT * FROM users WHERE id IN (SELECT id_user FROM liked_film WHERE id_film = ?)";

        return findMany(query,idFilm);
    }
}
