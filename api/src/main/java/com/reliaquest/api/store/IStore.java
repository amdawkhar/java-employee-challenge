package com.reliaquest.api.store;

import com.reliaquest.api.model.Employee;
import java.util.*;
import lombok.NonNull;

public interface IStore<T> {

    Optional<T> findById(@NonNull UUID uuid);

    List<T> getByName(@NonNull String name);

    T deleteById(@NonNull UUID uuid);

    T create(@NonNull T employee);

    List<T> getAll();

    Optional<T> getHighestSalaryOfEmployees();

    List<Employee> getTopSalaried(int level);
}
