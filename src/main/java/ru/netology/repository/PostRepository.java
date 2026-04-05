package ru.netology.repository;

import ru.netology.model.Post;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

@Repository
public class PostRepository {
    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Post> all() {
        return posts.values().stream()
                .sorted(Comparator.comparing(Post::getId))
                .collect(Collectors.toList());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        if (post == null) {
            throw new IllegalArgumentException("Post cannot be null");
        }

        long id = post.getId();

        if (id == 0) {
            // Create new post
            long newId = idGenerator.getAndIncrement();
            Post newPost = new Post(newId, post.getContent());
            posts.put(newId, newPost);
            return newPost;
        } else {
            // Update existing post
            // Стратегия: если пост не найден - создаём новый с этим ID
            // Альтернативно можно выбросить исключение, но выбрана стратегия UPSERT
            Post existingPost = posts.get(id);
            if (existingPost == null) {
                // Обновляем генератор ID, если переданный ID больше текущего
                updateIdGeneratorIfNeeded(id);
                Post newPost = new Post(id, post.getContent());
                posts.put(id, newPost);
                return newPost;
            } else {
                // Обновляем существующий пост
                Post updatedPost = new Post(id, post.getContent());
                posts.put(id, updatedPost);
                return updatedPost;
            }
        }
    }

    public void removeById(long id) {
        Post removed = posts.remove(id);
        if (removed == null) {
            throw new NoSuchElementException("Post with id " + id + " not found");
        }
    }

    private void updateIdGeneratorIfNeeded(long id) {
        while (idGenerator.get() <= id) {
            idGenerator.compareAndSet(idGenerator.get(), id + 1);
        }
    }
}