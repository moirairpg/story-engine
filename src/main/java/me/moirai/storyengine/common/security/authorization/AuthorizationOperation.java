package me.moirai.storyengine.common.security.authorization;

public final class AuthorizationOperation {

    public static final String UPDATE_WORLD = "UPDATE_WORLD";
    public static final String DELETE_WORLD = "DELETE_WORLD";
    public static final String VIEW_WORLD = "VIEW_WORLD";
    public static final String MANAGE_WORLD_PERMISSIONS = "MANAGE_WORLD_PERMISSIONS";

    public static final String UPDATE_ADVENTURE = "UPDATE_ADVENTURE";
    public static final String DELETE_ADVENTURE = "DELETE_ADVENTURE";
    public static final String VIEW_ADVENTURE = "VIEW_ADVENTURE";
    public static final String MANAGE_ADVENTURE_PERMISSIONS = "MANAGE_ADVENTURE_PERMISSIONS";
    public static final String PLAY_ADVENTURE = "PLAY_ADVENTURE";
    public static final String INVITE_TO_ADVENTURE = "INVITE_TO_ADVENTURE";
    public static final String DECLINE_ADVENTURE_INVITATION = "DECLINE_ADVENTURE_INVITATION";
    public static final String JOIN_ADVENTURE_WITH_CHARACTER = "JOIN_ADVENTURE_WITH_CHARACTER";
    public static final String REMOVE_CHARACTER_FROM_ADVENTURE = "REMOVE_CHARACTER_FROM_ADVENTURE";

    public static final String RETRY_NARRATION = "RETRY_NARRATION";
    public static final String EDIT_MESSAGE = "EDIT_MESSAGE";
    public static final String EDIT_MESSAGE_AND_GENERATE_OUTPUT = "EDIT_MESSAGE_AND_GENERATE_OUTPUT";

    public static final String SEARCH_USERS = "SEARCH_USERS";
    public static final String MANAGE_USER = "MANAGE_USER";
    public static final String UPDATE_USER = "UPDATE_USER";
    public static final String UPDATE_USER_DETAILS = "UPDATE_USER_DETAILS";
    public static final String UPDATE_USERS_ACTIVE_STATE = "UPDATE_USERS_ACTIVE_STATE";
    public static final String DELETE_USERS = "DELETE_USERS";
    public static final String UPDATE_USER_USERNAME = "UPDATE_USER_USERNAME";

    public static final String MANAGE_NOTIFICATION = "MANAGE_NOTIFICATION";
    public static final String VIEW_NOTIFICATION = "VIEW_NOTIFICATION";

    public static final String VIEW_PLAYER_CHARACTER = "VIEW_PLAYER_CHARACTER";
    public static final String UPDATE_PLAYER_CHARACTER = "UPDATE_PLAYER_CHARACTER";
    public static final String UPDATE_CHARACTER_SHEET = "UPDATE_CHARACTER_SHEET";
    public static final String DELETE_PLAYER_CHARACTER = "DELETE_PLAYER_CHARACTER";
    public static final String VIEW_PLAYER_CHARACTER_ADVENTURES = "VIEW_PLAYER_CHARACTER_ADVENTURES";

    private AuthorizationOperation() {
    }
}
