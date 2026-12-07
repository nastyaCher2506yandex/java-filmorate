package ru.yandex.practicum.filmorate;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.*;
import ru.yandex.practicum.filmorate.dto.LikeFilmsDto;
import ru.yandex.practicum.filmorate.dto.PopularFilmDto;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.dal.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;


@JdbcTest
@AutoConfigureTestDatabase
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class FilmorateApplicationTests {

	//все класс для работ с базой данных
	private final UserDbStorage userStorage;
	private final LikeFilmDbStorage likeFilmDbStorage;
	private final FilmDbStorage filmDbStorage;
	private final GenreDbStorage genreDbStorage;
	private final RatingDbStorage ratingDbStorage;
	private final PopularFilmDbStorage popularFilmDbStorage;
	private final FriendshipDbStorage friendshipDbStorage;

	//установка связей
	@TestConfiguration
	@ComponentScan(basePackageClasses = UserDbStorage.class)
	static class JdbcComponentsConfig {
	}

	//тестирование поиска пользователя по id
	@Test
	void testFindUserById() {
		//добавление пользователя
		User user = new User();

		user.setEmail("example@fdk.ff");
		user.setName("Name 2");
		user.setLogin("Login2");
		user.setBirthday(LocalDate.of(1980,4,4));

		User result = userStorage.addUser(user);

		//проверка корректного поиска по id
		Optional<User> userOptional = userStorage.findByIdUser(result.getId());

		assertThat(userOptional)
				.isPresent()
				.hasValueSatisfying(u ->
						assertThat(u).hasFieldOrPropertyWithValue("id", result.getId()));
	}

	//тестирование создания нового пользователя
	@Test
	void testCreateUser() {
		//добавление пользователей
		User user = new User();
		user.setEmail("fjdlkfj@fdk.ff");
		user.setName("Name 1");
		user.setLogin("Login1");
		user.setBirthday(LocalDate.of(1980,4,4));

		User result = userStorage.addUser(user);

		//проверка на корректность создания пользователя
		assertThat(result).hasFieldOrPropertyWithValue("id", user.getId());
		assertThat(result).hasFieldOrPropertyWithValue("name", "Name 1");
		assertThat(result).hasFieldOrPropertyWithValue("login", "Login1");
	}

	//тестирование создания нового пользователя
	//некорректные данные
	@Test
	void testIncorrectDataCreateUser() {
		//не указать данные
		User user = new User();
		user.setEmail("fjdlkfj@fdk.ff");
		user.setName("Name 1");
		user.setBirthday(LocalDate.of(1980,4,4));

		assertThrows(Throwable.class,() -> userStorage.addUser(user));

		User user1 = new User();
		user1.setEmail("fjdlkfj@fdk.ff");
		user1.setName("Name 1");
		user1.setLogin("Login1");
		user1.setBirthday(LocalDate.of(1980,4,4));

		userStorage.addUser(user1);

		//если будут одинаковые значение у полей с UNIQUE
		User user2 = new User();
		user2.setEmail("fjdlkfj@fdk.ff");
		user2.setName("Name 3");
		user2.setLogin("Loginr545");
		user2.setBirthday(LocalDate.of(1980,4,4));

		assertThrows(Throwable.class,() -> userStorage.addUser(user2));
	}

	//тестирование получения всех пользователей и размера
	@Test
	void testFindAllAndSizeUser() {
		//проверка получения всех пользователей
		Collection<User> users = userStorage.findAll();

		assertEquals(0,userStorage.sizeUser());
		assertEquals(0,users.size());

		//добавление пользователей
		User user1 = new User();
		user1.setEmail("fjdlkfjsfsd@fdk.ff");
		user1.setName("Name 1");
		user1.setLogin("Login4");
		user1.setBirthday(LocalDate.of(1980,4,4));

		User user2 = new User();
		user2.setEmail("fjdlkfjsxcss@fdk.ff");
		user2.setName("Name 1");
		user2.setLogin("Login6");
		user2.setBirthday(LocalDate.of(1980,4,4));

		User result1 = userStorage.addUser(user1);
		User result2 = userStorage.addUser(user2);

		//проверка получения всех пользователей
		users = userStorage.findAll();

		assertEquals(2,userStorage.sizeUser());
		assertEquals(2,users.size());

		//проверка корректного получение пользователя по почте
		Optional<User> user3 = userStorage.findByEmail("fjdlkfjsxcss@fdk.ff");

		assertThat(user3)
				.isPresent()
				.hasValueSatisfying(u ->
						assertThat(u).hasFieldOrPropertyWithValue("id", result2.getId()));
	}

	//тестирование обновления данных пользователя
	@Test
	void testUpdateUser() {
		//добавление пользователя
		User user1 = new User();
		user1.setEmail("fjdlkfjsfsd@fdk.ff");
		user1.setName("Name 1");
		user1.setLogin("Login4");
		user1.setBirthday(LocalDate.of(1980,4,4));

		User result1 = userStorage.addUser(user1);

		//заполнение пользователя, с помощью которого будет происходить обновление данных
		User user2 = new User();
		user2.setId(result1.getId());
		user2.setName("Леша");

		//проверка корректного обновления данных пользователя
		assertEquals(user2.getId(),result1.getId());
		result1.setName("Леша");

		User result = userStorage.updateUser(result1);

		assertThat(result).hasFieldOrPropertyWithValue("id", user2.getId());
		assertThat(result).hasFieldOrPropertyWithValue("login", result1.getLogin());
		assertThat(result).hasFieldOrPropertyWithValue("name", user2.getName());
	}

	//тестирование обновления данных пользователя
	//некорректные даные
	@Test
	void testIncorrectUpdateUser() {
		//добавление пользователя
		User user1 = new User();
		user1.setEmail("fjdlkfjsfsd@fdk.ff");
		user1.setName("Name 1");
		user1.setLogin("Login4");
		user1.setBirthday(LocalDate.of(1980,4,4));

		User result1 = userStorage.addUser(user1);

		User user2 = new User();
		user2.setEmail("fjdlkfj@fdk.ff");
		user2.setName("Name 1");
		user2.setLogin("Login1");
		user2.setBirthday(LocalDate.of(1980,4,4));

		User result2 = userStorage.addUser(user2);

		//заполнение пользователя, с помощью которого будет происходить обновление данных
		//указываем одинаковую с другим пользователем почту
		User user3 = new User();
		user3.setId(result1.getId());
		user3.setEmail(result2.getEmail());

		//проверка что добавление не происходит
		assertEquals(user3.getId(),result1.getId());
		result1.setEmail(user3.getEmail());

		assertThrows(Throwable.class,() -> userStorage.updateUser(result1));
	}

	//тестируем добавления фильмов, лайков
	//получение всех пользователей, которые поставили лайк
	//удаление лайков
	@Test
	void testCreateFilmsAndLike() {
		//создание фильмов для тестов
		Film film = new Film();
		film.setName("Матрица");
		film.setDescription("Культовый киберпанк-боевик");
		film.setReleaseDate(LocalDate.of(1999, 3, 31));
		film.setDuration(136);
		film.setRating(ratingDbStorage.findById(1).get());

		filmDbStorage.addFilm(film);

		//создание пользователей для тестов
		User user1 = new User();
		user1.setEmail("fjdlkfjsfsd@fdk.ff");
		user1.setName("Name 1");
		user1.setLogin("Login4");
		user1.setBirthday(LocalDate.of(1980,4,4));

		User result1 = userStorage.addUser(user1);

		User user2 = new User();
		user2.setEmail("fjdlkfj@fdk.ff");
		user2.setName("Name 1");
		user2.setLogin("Login1");
		user2.setBirthday(LocalDate.of(1980,4,4));

		User result2 = userStorage.addUser(user2);

		//добавление лайков
		LikeFilmsDto like1 = likeFilmDbStorage.addLike(result1.getId(),film.getId());
		LikeFilmsDto like2 = likeFilmDbStorage.addLike(result2.getId(),film.getId());

		//если подать некорретные id
		assertThrows(Throwable.class,() -> likeFilmDbStorage.addLike(11000L,10000L));

		//проврека на правильное добавление лайка
		List<User> likedUser = new ArrayList<>(userStorage.findUserLikedFilm(film.getId()));

		assertThat(likedUser.get(0))
						.hasFieldOrPropertyWithValue("id", result1.getId());
		assertThat(likedUser.get(1))
				.hasFieldOrPropertyWithValue("id", result2.getId());

		//удаляем лайки
		LikeFilmsDto like3 = likeFilmDbStorage.removeLike(result1.getId(),film.getId());

		List<User> likedUser2 = new ArrayList<>(userStorage.findUserLikedFilm(film.getId()));

		assertThat(likedUser2.get(0))
				.hasFieldOrPropertyWithValue("id", result2.getId());

		//если подать некорретные id
		assertThrows(Throwable.class,() -> likeFilmDbStorage.removeLike(11000L,10000L));

		//найти количество лайков на фильме
		Optional<LikeFilmsDto> likeFilmsDto = likeFilmDbStorage.findLikedFilm(film.getId());

		assertEquals(1,likeFilmsDto.get().getLike().size());
	}

	//тестирование обновления фильма
	@Test
	void testUpdateFilm() {
		//создание фильмов для тестов
		Film film = new Film();
		film.setName("Матрица");
		film.setDescription("Культовый киберпанк-боевик");
		film.setReleaseDate(LocalDate.of(1999, 3, 31));
		film.setDuration(136);
		film.setRating(ratingDbStorage.findById(1).get());

		filmDbStorage.addFilm(film);

		Film film1 = new Film();
		film1.setId(film.getId());
		film1.setName("City Of City");

		//проверяем на соответствие и преобразуем первый
		assertEquals(film1.getId(),film.getId());
		film.setName(film1.getName());

		Film result = filmDbStorage.updateFilm(film);

		assertThat(result)
				.hasFieldOrPropertyWithValue("id", film1.getId());

		assertThat(result)
				.hasFieldOrPropertyWithValue("name", film1.getName());

		//если не указать id
		Film film2 = new Film();
		film2.setName("jfdjfk");

		assertNotEquals(film2.getId(),film.getId());
		film2.setDescription(film.getDescription());
		film2.setReleaseDate(film.getReleaseDate());
		film2.setDuration(film.getDuration());
		film2.setRating(film.getRating());

		assertThrows(Throwable.class,() -> filmDbStorage.updateFilm(film2));

		Optional<Film> result2 = filmDbStorage.findByIdFilm(film.getId());

		assertThat(result2)
				.isPresent()
				.hasValueSatisfying(u ->
						assertThat(u).hasFieldOrPropertyWithValue("id", film.getId()));
	}

	//тестирование поиска всей информации о фильмах
	@Test
	void testFindAllAndSize() {
		//проверка получение всех фильмов
		Collection<Film> films = filmDbStorage.findAll();

		assertEquals(0,films.size());
		assertEquals(0,filmDbStorage.sizeFilms());

		//проверка на добавления фильмов
		//если не указать одно значение
		Film film = new Film();
		film.setName("Матрица");
		film.setDescription("Культовый киберпанк-боевик");
		film.setReleaseDate(LocalDate.of(1999, 3, 31));
		film.setDuration(136);

		assertThrows(Throwable.class,() -> filmDbStorage.addFilm(film));

		assertEquals(0,films.size());
		assertEquals(0,filmDbStorage.sizeFilms());

		//если указать все значение (добавление недостающего элемента)
		film.setRating(ratingDbStorage.findById(1).get());

		filmDbStorage.addFilm(film);

		//проверка корректное получение всех фильмов
		films = filmDbStorage.findAll();

		assertEquals(1,films.size());
		assertEquals(1,filmDbStorage.sizeFilms());
	}

	//тестирование получение данных о рейтингах
	@Test
	void testRatingAllAndFindById() {
		Collection<Rating> ratings = ratingDbStorage.findAll();

		assertEquals(5,ratings.size());
	}

	//тестирование получения данных о друзьях
	@Test
	void testWorkFriendship() {
		//добавление пользователей для тестов
		User user1 = new User();
		user1.setEmail("testuser1@mail.ru");
		user1.setBirthday(LocalDate.of(2000,5,1));
		user1.setLogin("Login1");
		user1.setName("Name 1");

		userStorage.addUser(user1);

		User user2 = new User();
		user2.setEmail("testuser2@mail.ru");
		user2.setBirthday(LocalDate.of(2000,5,1));
		user2.setLogin("Login2");
		user2.setName("Name 2");
		userStorage.addUser(user2);

		//добавление в друзья
		//если указать неверные id
		assertThrows(Throwable.class,() -> friendshipDbStorage.addFriend(123232,1321323));

		//если указать правильный id
		friendshipDbStorage.addFriend(user1.getId(),user2.getId());

		//проверка на корректность добавления в друзья
		List<User> friends = new ArrayList<>(friendshipDbStorage.findListFriendsUser(user1.getId()));

		assertThat(friends.get(0))
				.hasFieldOrPropertyWithValue("id",user2.getId());

		//удаление из друзей
		//если указать неверные id
		assertThrows(Throwable.class,() -> friendshipDbStorage.removeFriend(123232,1321323));

		//если указать правильный id
		friendshipDbStorage.removeFriend(user1.getId(),user2.getId());

		//проверка на корректное удаление из друзей
		friends = new ArrayList<>(friendshipDbStorage.findListFriendsUser(user1.getId()));

		assertEquals(0,friends.size());
	}

	//тестирование поиска общих друзей
	@Test
	void testWorkCommonFriends() {
		//создание пользователей для тестов
		User user1 = new User();
		user1.setEmail("testuser1@mail.ru");
		user1.setBirthday(LocalDate.of(2000,5,1));
		user1.setLogin("Login1");
		user1.setName("Name 1");

		userStorage.addUser(user1);

		User user2 = new User();
		user2.setEmail("testuser2@mail.ru");
		user2.setBirthday(LocalDate.of(2000,5,1));
		user2.setLogin("Login2");
		user2.setName("Name 2");
		userStorage.addUser(user2);

		User user3 = new User();
		user3.setEmail("testuser3@mail.ru");
		user3.setBirthday(LocalDate.of(2000,5,1));
		user3.setLogin("Login3");
		user3.setName("Name 3");
		userStorage.addUser(user3);

		//добавление в друзья
		friendshipDbStorage.addFriend(user1.getId(),user2.getId());
		friendshipDbStorage.addFriend(user3.getId(),user2.getId());

		//проверка на корректность вывода общих друзей
		List<User> commonFriends = new ArrayList<>(friendshipDbStorage.findCommonFriends(user1.getId(),user3.getId()));

		assertThat(commonFriends.get(0))
				.hasFieldOrPropertyWithValue("id",user2.getId());
	}

	//тестирование работы популярных фильмо
	@Test
	void testPopularFilm() {
		//создание пользователей для тестов
		User user1 = new User();
		user1.setEmail("testuser1@mail.ru");
		user1.setBirthday(LocalDate.of(2000,5,1));
		user1.setLogin("Login1");
		user1.setName("Name 1");

		userStorage.addUser(user1);

		User user2 = new User();
		user2.setEmail("testuser2@mail.ru");
		user2.setBirthday(LocalDate.of(2000,5,1));
		user2.setLogin("Login2");
		user2.setName("Name 2");
		userStorage.addUser(user2);

		User user3 = new User();
		user3.setEmail("testuser3@mail.ru");
		user3.setBirthday(LocalDate.of(2000,5,1));
		user3.setLogin("Login3");
		user3.setName("Name 3");
		userStorage.addUser(user3);

		//создание фильмы для тестов
		Film film1 = new Film();
		film1.setName("Матрица");
		film1.setDescription("Культовый киберпанк-боевик");
		film1.setReleaseDate(LocalDate.of(1999, 3, 31));
		film1.setDuration(136);
		film1.setRating(ratingDbStorage.findById(1).get());

		filmDbStorage.addFilm(film1);

		Film film2 = new Film();
		film2.setName("Ребекка");
		film2.setDescription("Культовый киберпанк-боевик");
		film2.setReleaseDate(LocalDate.of(1999, 3, 31));
		film2.setDuration(136);
		film2.setRating(ratingDbStorage.findById(4).get());

		filmDbStorage.addFilm(film2);

		Film film3  = new Film();
		film3.setName("Лед");
		film3.setDescription("Культовый киберпанк-боевик");
		film3.setReleaseDate(LocalDate.of(1999, 3, 31));
		film3.setDuration(136);
		film3.setRating(ratingDbStorage.findById(4).get());

		filmDbStorage.addFilm(film3);

		//добавление лайков
		likeFilmDbStorage.addLike(user1.getId(),film1.getId());
		likeFilmDbStorage.addLike(user2.getId(),film1.getId());

		likeFilmDbStorage.addLike(user1.getId(),film3.getId());

		likeFilmDbStorage.addLike(user2.getId(),film2.getId());
		likeFilmDbStorage.addLike(user1.getId(),film2.getId());
		likeFilmDbStorage.addLike(user3.getId(),film2.getId());

		//проверка корректности вывода данных при получении популярных фильмов
		List<PopularFilmDto> popularFilmDtos = new ArrayList<>(popularFilmDbStorage.findPopularFilm(3));

		assertThat(popularFilmDtos.get(0))
				.hasFieldOrPropertyWithValue("id",film2.getId());
		assertThat(popularFilmDtos.get(1))
				.hasFieldOrPropertyWithValue("id",film1.getId());
		assertThat(popularFilmDtos.get(2))
				.hasFieldOrPropertyWithValue("id",film3.getId());

		assertEquals(3,popularFilmDtos.size());
	}

	//тестирование работы жанров
	@Test
	void testWorkGenre() {
		//проверка на правильность вывода всего списка жанров
		Collection<Genre> genres = genreDbStorage.findAll();

		assertEquals(6,genres.size());

		//проверка на неправильный id
		Optional<Genre> genreNotFound = genreDbStorage.findById(9);

		assertThrows(Throwable.class, genreNotFound::get);

		//проверка на правильный id
		Optional<Genre> genre = genreDbStorage.findById(4);

		assertThat(genre)
				.isPresent()
				.hasValueSatisfying(g -> {
						assertThat(g).hasFieldOrPropertyWithValue("id", 4L);
						assertThat(g).hasFieldOrPropertyWithValue("name", "Триллер");
					}
				);

		//создание фильма для теста
		Collection<Genre> genresFilm = new ArrayList<>();
		genresFilm.add(genreDbStorage.findById(4).get());
		genresFilm.add(genreDbStorage.findById(1).get());

		Film film = new Film();
		film.setName("Лед");
		film.setDescription("Культовый киберпанк-боевик");
		film.setReleaseDate(LocalDate.of(1999, 3, 31));
		film.setDuration(136);
		film.setRating(ratingDbStorage.findById(4).get());
		film.setGenres(genresFilm);

		filmDbStorage.addFilm(film);
		film.getGenres()
			.forEach(g -> genreDbStorage.addGenreFilm(film.getId(), g.getId()));

		//проверерка на соответствие жанров после создания
		List<Genre> genresFilmDb = new ArrayList<>(genreDbStorage.findGenreFilm(film.getId()));

		assertThat(genresFilmDb.get(0))
				.hasFieldOrPropertyWithValue("id",1L);
		assertThat(genresFilmDb.get(1))
				.hasFieldOrPropertyWithValue("id",4L);

		//проверка удаления жанров целиком
		genreDbStorage.removeGenresFilm(film.getId());

		List<Genre> genresFilmDbRem = new ArrayList<>(genreDbStorage.findGenreFilm(film.getId()));

		assertEquals(0,genresFilmDbRem.size());

	}
}