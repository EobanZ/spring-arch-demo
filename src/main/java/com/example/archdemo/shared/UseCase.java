package com.example.archdemo.shared;

public interface UseCase<C, R> {
    R execute(C command);
}
