package vn.pawmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.pawmart.entity.BlogPost;
import vn.pawmart.entity.PostCategory;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {

    List<BlogPost> findAllByOrderByPublishedAtDesc();

    List<BlogPost> findByCategoryOrderByPublishedAtDesc(PostCategory category);

    List<BlogPost> findTop6ByOrderByPublishedAtDesc();

    Optional<BlogPost> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
