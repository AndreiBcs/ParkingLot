package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.entities.User;
import com.parking.parkinglot.entities.UserGroup;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class UsersBean {

    private static final Logger LOG = Logger.getLogger(UsersBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    @Inject
    PasswordBean passwordBean;

    public List<UserDto> findAllUsers() {
        LOG.info("findAllUsers");
        try{
            TypedQuery<User> typedQuery = entityManager
                    .createQuery("SELECT u FROM User u", User.class);

            List<User> users = typedQuery.getResultList();

            return copyUsersToDto(users);
        } catch (Exception e){
            throw new EJBException(e);
        }
    }

    private List<UserDto> copyUsersToDto(List<User> users){
        List<UserDto> dtos = new ArrayList<>();

        users.forEach(u -> {
            dtos.add(new UserDto(
                    u.getId(),
                    u.getUsername(),
                    u.getEmail()
            ));
        });

        return dtos;
    }

    public void createUser(
            String username,
            String email,
            @NotBlank String password,
            Collection<String> groups) {
        LOG.info("createUser");

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(passwordBean.convertToSha256(password));
        entityManager.persist(newUser);
        assignGroupsToUser(username, groups);
    }

    public UserDto findById(Long id) {
        User user = entityManager.find(User.class, id);
        return user == null ? null : new UserDto(id, user.getUsername(), user.getEmail());
    }

    public List<String> findGroups(String username) {
        return entityManager.createQuery(
                "SELECT g.userGroup FROM UserGroup g WHERE g.username = :username", String.class)
                .setParameter("username", username)
                .getResultList();
    }

    public boolean updateUser(Long id, String username, String email, String password,
                              Collection<String> groups) {
        User user = entityManager.find(User.class, id);
        if (user == null) {
            return false;
        }

        entityManager.createQuery("DELETE FROM UserGroup g WHERE g.username = :username")
                .setParameter("username", user.getUsername())
                .executeUpdate();
        user.setUsername(username);
        user.setEmail(email);
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordBean.convertToSha256(password));
        }
        assignGroupsToUser(username, groups);
        return true;
    }

    private void assignGroupsToUser(
            String username,
            Collection<String> groups) {
        LOG.info("assignGroupsToUser");

        for (String group : groups) {
            UserGroup userGroup = new UserGroup();
            userGroup.setUsername(username);
            userGroup.setUserGroup(group);
            entityManager.persist(userGroup);
        }
    }

    public Collection<String> findUsernamesByUserIds(Collection<Long> userIds){
        return entityManager
                .createQuery("SELECT u.username FROM User u Where u.id IN :userIds", String.class)
                .setParameter("userIds", userIds)
                .getResultList();
    }
}
