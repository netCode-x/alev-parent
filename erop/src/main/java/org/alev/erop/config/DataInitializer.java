package org.alev.erop.config;

import lombok.RequiredArgsConstructor;
import org.alev.erop.entity.*;
import org.alev.erop.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SiteConfigRepository siteConfigRepository;
    private final ProfileRepository profileRepository;
    private final ProfileSkillRepository skillRepository;
    private final ProfileLinkRepository linkRepository;
    private final FeatureSlideRepository slideRepository;
    private final AdminUserRepository adminUserRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        initSiteConfig();
        initProfile();
        initSlides();
        AdminUserEntity admin = initAdmin();
        initBlogData(admin);
    }

    private void initSiteConfig() {
        if (siteConfigRepository.existsById(1L)) {return;};
        SiteConfigEntity e = new SiteConfigEntity();
        e.setId(1L);
        e.setSiteName("ALEX.DEV");
        e.setLogoBadge("A");
        e.setStartDate(LocalDateTime.of(2019, 1, 15, 0, 0));
        e.setNavHeight(64);
        e.setIcp("豫ICP备2020031040号-1");
        e.setPoweredBy("基于开源项目 ThriveX 构建");
        e.setFooterBio("一直对网站开发领域很感兴趣，从小就希望有一个属于自己的网站，在2017年时候成功进入站长圈，并通过各种自学，以及各种折腾，才有了你现在看到的这个网站");
        e.setFooterAvatar("🧑🏻‍💻");
        siteConfigRepository.save(e);
    }

    private void initProfile() {
        if (!profileRepository.existsById(1L)) {
            ProfileEntity p = new ProfileEntity();
            p.setId(1L);
            p.setName("Alex");
            p.setAvatar("🧑🏻‍💻");
            p.setTitle("前端开发者");
            p.setSubtitle("前端开发者 · React / TypeScript");
            p.setBio("你好，我是 Alex，一名前端开发者。日常工作是写 React 和 TypeScript，业余时间喜欢折腾构建工具与设计系统。\n\n这个博客是我的第二个大脑，用来沉淀技术笔记和阶段性的思考。如果这里的内容帮到了你，欢迎通过下面的方式联系我。");
            profileRepository.save(p);
        }

        if (skillRepository.count() == 0) {
            List<String> skills = List.of("React", "TypeScript", "SCSS", "Vite", "Node.js", "工程化");
            int i = 1;
            for (String s : skills) {
                ProfileSkillEntity e = new ProfileSkillEntity();
                e.setProfileId(1L);
                e.setSkill(s);
                e.setSortOrder(i++);
                skillRepository.save(e);
            }
        }

        if (linkRepository.count() == 0) {
            saveLink("all", "GitHub", "https://github.com", "github.com/alex", "github", 1);
            saveLink("all", "Email", "mailto:hello@example.com", "hello@example.com", "email", 2);
            saveLink("all", "Twitter", "https://twitter.com", "@alex_dev", "twitter", 3);
        }
    }

    private void saveLink(String scene, String label, String href, String text, String type, int order) {
        ProfileLinkEntity e = new ProfileLinkEntity();
        e.setProfileId(1L);
        e.setScene(scene);
        e.setLabel(label);
        e.setHref(href);
        e.setDisplayText(text);
        e.setLinkType(type);
        e.setSortOrder(order);
        e.setEnabled(true);
        linkRepository.save(e);
    }
    private void saveCategory(String slug, String name, String description, String icon, int sortOrder) {
        CategoryEntity category = new CategoryEntity();
        category.setSlug(slug);
        category.setName(name);
        category.setDescription(description);
        category.setIcon(icon);
        category.setSortOrder(sortOrder);
        categoryRepository.save(category);
    }
    private void initSlides() {
        if (slideRepository.count() > 0) {return;};
        saveSlide("CLOUD BASE", "云计算底座", "中小企业的云计算底座",
                "主题云聚焦中小企业的数智化转型进程，以技术和数据为驱动，以产品和场景为载体，专注于打造云上业务服务能力，助力中小企业全面业务上云演化。", 1);
        saveSlide("DATA ENGINE", "数据驱动", "全链路数据驱动的业务中台",
                "打通多源业务数据，构建统一数据资产与实时分析能力，用可视化指标辅助团队决策，让每一次产品迭代都有数据支撑。", 2);
        saveSlide("SCENARIO", "场景体验", "面向场景的沉浸式云上体验",
                "从访问性能、交互细节到工程化交付，围绕真实业务场景持续打磨体验，兼顾稳定性、扩展性与视觉一致性。", 3);
    }

    private void saveSlide(String badge, String shortLabel, String title, String desc, int order) {
        FeatureSlideEntity e = new FeatureSlideEntity();
        e.setBadge(badge);
        e.setShortLabel(shortLabel);
        e.setTitle(title);
        e.setDescription(desc);
        e.setSortOrder(order);
        e.setEnabled(true);
        slideRepository.save(e);
    }

    private AdminUserEntity initAdmin() {
        return adminUserRepository.findByUsername("admin").orElseGet(() -> {
            AdminUserEntity admin = new AdminUserEntity();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setNickname("Alex");
            admin.setEmail("hello@example.com");
            admin.setAvatarUrl("🧑🏻‍💻");
            admin.setRole("ADMIN");
            admin.setEnabled(true);
            return adminUserRepository.save(admin);
        });
    }

    private void initBlogData(AdminUserEntity admin) {
        if (categoryRepository.count() == 0) {
            saveCategory("frontend", "前端开发", "前端相关技术文章", "💻", 1);
            saveCategory("backend", "后端技术", "后端与架构相关文章", "⚙️", 2);
            saveCategory("notes", "随笔杂谈", "生活与随想", "📝", 3);
        }

        if (tagRepository.count() == 0) {
            for (String name : List.of("React", "TypeScript", "JavaScript", "性能优化", "SCSS", "Vite", "Node.js", "工程化")) {
                TagEntity t = new TagEntity();
                t.setName(name);
                t.setSlug(name.toLowerCase().replace(" ", "-"));
                tagRepository.save(t);
            }
        }

        if (postRepository.count() == 0) {
            CategoryEntity frontend = categoryRepository.findBySlug("frontend").orElse(null);
            CategoryEntity notes = categoryRepository.findBySlug("notes").orElse(null);

            TagEntity react = tagRepository.findByName("React").orElse(null);
            TagEntity ts = tagRepository.findByName("TypeScript").orElse(null);
            TagEntity perf = tagRepository.findByName("性能优化").orElse(null);
            TagEntity js = tagRepository.findByName("JavaScript").orElse(null);
            TagEntity vite = tagRepository.findByName("Vite").orElse(null);

            PostEntity p1 = new PostEntity();
            p1.setSlug("react-render-performance");
            p1.setTitle("React 渲染性能优化：从几行代码说起");
            p1.setSummary("组件又卡了？了解 React.memo、useMemo 和 useCallback 的正确使用姿势，避免无效的重复渲染。");
            p1.setContent("""
                    ## 为什么组件会重新渲染？

                    在 React 中，只要父组件重新渲染，子组件默认也会跟着重新渲染，即使它接收的 props 没有发生任何改变。

                    ```tsx
                    const Child = React.memo(function Child({ value }: { value: number }) {
                      return <div>{value}</div>;
                    });""");
    }}}

