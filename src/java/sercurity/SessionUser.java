/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sercurity;

import java.io.Serializable;
import java.util.Set;

/**
 *
 * @author Vu Duc Hai
 */
public class SessionUser implements Serializable{
    private final Long id;
    private final String username;
    private final Set<String> roles;

    public SessionUser(Long id, String username, Set<String> roles) {
        this.id = id;
        this.username = username;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public boolean hasAnyRole(Set<String> required) {
        for (String r : required) {
            if (roles.contains(r)) {
                return true;
            }
        }
        return false;
    }
}
