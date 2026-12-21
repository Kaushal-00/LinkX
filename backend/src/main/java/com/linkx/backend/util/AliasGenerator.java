package com.linkx.backend.util;

import com.linkx.backend.repository.ILinkRepository;
import com.linkx.backend.exception.AliasAlreadyExistsException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AliasGenerator {

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                    + "abcdefghijklmnopqrstuvwxyz"
                    + "0123456789";

    private static final int CODE_LENGTH = 7;

    private static final int MAX_ATTEMPTS = 10;

    private final SecureRandom random = new SecureRandom();

    private final ILinkRepository linkRepository;


    // Constructor Injection

    @Autowired
    public AliasGenerator(ILinkRepository linkRepository) {
        this.linkRepository = linkRepository;
    }


    // Generate Random Alias

    private String generateRandomAlias() {

        StringBuilder alias = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {

            int index = random.nextInt(CHARACTERS.length());

            alias.append(CHARACTERS.charAt(index));
        }

        return alias.toString();
    }


    // Check Alias Availability

    public boolean isAliasAvailable(String alias) {

        return !linkRepository.existsByShortCode(alias);
    }


    // Generate Available Random Alias

    public String generateUniqueAlias() {

        for (int i = 0; i < MAX_ATTEMPTS; i++) {

            String alias = generateRandomAlias();

            if (isAliasAvailable(alias)) {
                return alias;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique short code"
        );
    }


    // Resolve Random or Custom Alias

    public String resolveAlias(String customAlias) {

        if (customAlias == null) {
            return generateUniqueAlias();
        }

        if (!isAliasAvailable(customAlias)) {
            throw new AliasAlreadyExistsException(customAlias);
        }

        return customAlias;
    }
}