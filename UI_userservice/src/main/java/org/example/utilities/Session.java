package org.example.utilities;

import org.example.model.entity.User;

// This keeps track of the currently logged-in user across all windows
public class Session {
    public static User currentUser = null;
}