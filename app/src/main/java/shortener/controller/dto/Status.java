package shortener.controller.dto;

public enum Status {
    ok,
    insufficientPrivileges,
    invalidLinkId,
    invalidOriginalLink,
    invalidDaysToExpire
}
