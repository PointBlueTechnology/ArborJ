package com.pointbluetech.arborj.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainControllerTest {

    @Test
    @DisplayName("parentDnOf strips the first RDN for a multi-RDN DN")
    void parentOfMultiRdn() {
        assertEquals("ou=People,dc=example,dc=com",
                MainController.parentDnOf("cn=Alice,ou=People,dc=example,dc=com"));
    }

    @Test
    @DisplayName("parentDnOf returns empty string for a top-level DN")
    void parentOfTopLevel() {
        // Regression: used to return the DN itself, leaving the tree-root
        // node un-refreshed after a top-level container was deleted.
        assertEquals("", MainController.parentDnOf("o=data"));
        assertEquals("", MainController.parentDnOf("dc=com"));
    }

    @Test
    @DisplayName("parentDnOf handles escaped commas in the RDN")
    void parentOfEscapedCommaRdn() {
        assertEquals("ou=People,dc=example,dc=com",
                MainController.parentDnOf("cn=Smith\\, Alice,ou=People,dc=example,dc=com"));
    }

    @Test
    @DisplayName("parentDnOf handles empty and null input")
    void parentOfEmptyOrNull() {
        assertEquals("", MainController.parentDnOf(""));
        assertEquals("", MainController.parentDnOf(null));
    }

    @Test
    @DisplayName("substituteValue swaps one value and keeps the others")
    void substituteKeepsOtherValues() {
        // Regression: editing one userPassword value in the hex editor sent a
        // REPLACE with only that value, deleting the attribute's other values.
        assertEquals(List.of("aa01", "ff", "cc03"),
                MainController.substituteValue(List.of("aa01", "BB02", "cc03"), "bb02", "ff"));
    }

    @Test
    @DisplayName("substituteValue appends when the old value is not in the list")
    void substituteAppendsWhenOldValueMissing() {
        assertEquals(List.of("aa01", "ff"),
                MainController.substituteValue(List.of("aa01"), "bb02", "ff"));
    }
}
