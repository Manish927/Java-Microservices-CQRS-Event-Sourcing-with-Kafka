package com.ecommerce.orderservice.application.mediator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Component
public class Mediator {
    private final ApplicationContext applicationContext;
    private final Map<Class<?>, CommandHandler<?, ?>> commandHandlers = new HashMap<>();
    private final Map<Class<?>, QueryHandler<?, ?>> queryHandlers = new HashMap<>();

    @Autowired
    public Mediator(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
        registerHandlers();
    }

    private void registerHandlers() {
        // Register all command handlers
        applicationContext.getBeansOfType(CommandHandler.class)
                .values()
                .forEach(handler -> {
                    Class<?> commandType = getCommandType(handler);
                    if (commandType != null) {
                        commandHandlers.put(commandType, handler);
                    }
                });

        // Register all query handlers
        applicationContext.getBeansOfType(QueryHandler.class)
                .values()
                .forEach(handler -> {
                    Class<?> queryType = getQueryType(handler);
                    if (queryType != null) {
                        queryHandlers.put(queryType, handler);
                    }
                });
    }

    @SuppressWarnings("unchecked")
    public <TCommand, TResult> TResult send(TCommand command) {
        CommandHandler<TCommand, TResult> handler = (CommandHandler<TCommand, TResult>) commandHandlers.get(command.getClass());
        if (handler == null) {
            throw new IllegalArgumentException("No handler found for command: " + command.getClass().getName());
        }
        return handler.handle(command);
    }

    @SuppressWarnings("unchecked")
    public <TQuery, TResult> TResult query(TQuery query) {
        QueryHandler<TQuery, TResult> handler = (QueryHandler<TQuery, TResult>) queryHandlers.get(query.getClass());
        if (handler == null) {
            throw new IllegalArgumentException("No handler found for query: " + query.getClass().getName());
        }
        return handler.handle(query);
    }

    private Class<?> getCommandType(CommandHandler<?, ?> handler) {
        Type[] interfaces = handler.getClass().getGenericInterfaces();
        for (Type interfaceType : interfaces) {
            if (interfaceType instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) interfaceType;
                if (paramType.getRawType().equals(CommandHandler.class)) {
                    Type[] typeArgs = paramType.getActualTypeArguments();
                    if (typeArgs.length > 0 && typeArgs[0] instanceof Class) {
                        return (Class<?>) typeArgs[0];
                    }
                }
            }
        }
        return null;
    }

    private Class<?> getQueryType(QueryHandler<?, ?> handler) {
        Type[] interfaces = handler.getClass().getGenericInterfaces();
        for (Type interfaceType : interfaces) {
            if (interfaceType instanceof ParameterizedType) {
                ParameterizedType paramType = (ParameterizedType) interfaceType;
                if (paramType.getRawType().equals(QueryHandler.class)) {
                    Type[] typeArgs = paramType.getActualTypeArguments();
                    if (typeArgs.length > 0 && typeArgs[0] instanceof Class) {
                        return (Class<?>) typeArgs[0];
                    }
                }
            }
        }
        return null;
    }
}
