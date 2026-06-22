package com.example.clothesstore;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Space;
import android.provider.MediaStore;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int colorText = Color.rgb(34, 31, 34);
    private static final int colorMuted = Color.rgb(132, 128, 134);
    private static final int colorLine = Color.rgb(232, 229, 232);
    private static final int colorPink = Color.rgb(244, 102, 190);
    private static final int colorPinkDark = Color.rgb(213, 62, 164);
    private static final int colorPeach = Color.rgb(255, 198, 151);
    private static final int colorSoft = Color.rgb(255, 246, 251);
    private static final int colorCard = Color.rgb(248, 246, 248);

    private final List<Product> products = new ArrayList<>();
    private final Set<Integer> favorites = new LinkedHashSet<>();
    private final Map<Integer, Integer> cart = new LinkedHashMap<>();
    private final Map<Integer, String> cartSizes = new LinkedHashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<String> addresses = new ArrayList<>();
    private final List<Runnable> backStack = new ArrayList<>();

    private LinearLayout root;
    private String selectedTab = "home";
    private String selectedCity = "Все";
    private Runnable currentScreen;
    private boolean restoringScreen;
    private Bitmap avatarBitmap;
    private UserProfile userProfile = new UserProfile("Екатерина Осина", "+7 900 000-00-00", "e@gmail.com", "Женский", "12.12.2006", "Калининград");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.WHITE);
        window.setNavigationBarColor(Color.WHITE);
        seedProducts();
        addresses.add("Калининград, ул. Тверская 15");
        favorites.add(1);
        favorites.add(12);
        showSplash();
    }

    private void seedProducts() {
        products.addAll(new ProductCatalog().createProducts());
    }

    private void setRoot() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        setContentView(root);
    }

    private LinearLayout scrollContent() {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout content = pageContent();
        scrollView.addView(content);
        root.addView(scrollView, new LinearLayout.LayoutParams(match(), 0, 1));
        return content;
    }

    private void enterScreen(Runnable screen) {
        if (!restoringScreen && currentScreen != null) {
            backStack.add(currentScreen);
        }
        restoringScreen = false;
        currentScreen = screen;
    }

    private void goBack() {
        if (backStack.isEmpty()) {
            showHome();
            return;
        }
        Runnable screen = backStack.remove(backStack.size() - 1);
        restoringScreen = true;
        screen.run();
    }

    private void showSplash() {
        enterScreen(() -> showSplash());
        selectedTab = "";
        FrameLayout screen = new FrameLayout(this);
        screen.setBackground(gradientBackground());
        setContentView(screen);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(28), dp(28), dp(28), dp(22));
        screen.addView(content, new FrameLayout.LayoutParams(match(), match()));

        content.addView(spacer(0, 1));
        TextView title = text("Добро пожаловать\nв Clothes Shop", 26, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setShadowLayer(8, 0, 2, Color.argb(70, 130, 62, 108));
        content.addView(title, new LinearLayout.LayoutParams(match(), wrap()));
        content.addView(spacer(0, 1));
        content.addView(primaryButton("Продолжить", view -> showHome()), new LinearLayout.LayoutParams(match(), dp(50)));
    }

    private void showHome() {
        enterScreen(() -> showHome());
        selectedTab = "home";
        setRoot();
        LinearLayout content = scrollContent();

        content.addView(homeSearchBlock());
        content.addView(sectionHeader("Новинки", "Смотреть все", view -> showProductListing("Новинки", firstProducts(18), true)));
        content.addView(horizontalProducts(firstProducts(8)));
        content.addView(sectionTitle("Разделы"));
        content.addView(categoryRow("Одежда", view -> showCategoryOverview("Одежда")));
        content.addView(categoryRow("Аксессуары", view -> showCategoryOverview("Аксессуары")));
        content.addView(categoryRow("Специальные предложения", colorPinkDark, view -> showSale()));
        content.addView(categoryRow("Магазины", view -> showStores()));
        content.addView(sectionTitle("Рекомендуем"));
        content.addView(productGrid(firstProducts(10), true));
        root.addView(bottomNavigation());
    }

    private View homeSearchBlock() {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        EditText search = searchInput("Поиск одежды");
        row.addView(search, new LinearLayout.LayoutParams(0, dp(46), 1));
        TextView notifications = roundIcon("♢", 19);
        notifications.setText("◦");
        notifications.setTextSize(30);
        notifications.setOnClickListener(view -> showNotifications());
        LinearLayout.LayoutParams notificationParams = new LinearLayout.LayoutParams(dp(46), dp(46));
        notificationParams.setMargins(dp(10), 0, 0, 0);
        row.addView(notifications, notificationParams);
        wrapper.addView(row);

        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(results);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                results.removeAllViews();
                String query = value.toString().trim().toLowerCase(Locale.ROOT);
                if (query.length() > 0) {
                    List<Product> foundProducts = searchProducts(query);
                    results.addView(sectionTitle("Результаты поиска"));
                    if (foundProducts.isEmpty()) {
                        results.addView(emptyState("Ничего не найдено", "Попробуйте другой запрос"));
                    } else {
                        results.addView(productGrid(foundProducts, true));
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        return wrapper;
    }

    private void showNotifications() {
        enterScreen(() -> showNotifications());
        selectedTab = "";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Уведомления", true, false, null));
        content.addView(notificationCard("Новая коллекция", "Нежные розовые и персиковые оттенки уже в каталоге."));
        content.addView(notificationCard("Скидка 25%", "Ваша скидочная карта активна в аккаунте."));
        content.addView(notificationCard("Доставка", "Добавьте адрес, чтобы быстрее оформить следующий заказ."));
        root.addView(bottomNavigation());
    }

    private void showCatalog() {
        enterScreen(() -> showCatalog());
        selectedTab = "catalog";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Каталог", false, false, null));
        content.addView(categoryRow("Одежда", view -> showCategoryOverview("Одежда")));
        content.addView(categoryRow("Аксессуары", view -> showCategoryOverview("Аксессуары")));
        content.addView(categoryRow("Специальные предложения", colorPinkDark, view -> showSale()));
        content.addView(categoryRow("Магазины", view -> showStores()));
        root.addView(bottomNavigation());
    }

    private void showCategoryOverview(String section) {
        enterScreen(() -> showCategoryOverview(section));
        selectedTab = "catalog";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar(section, true, false, null));
        String[] categories = "Одежда".equals(section)
                ? new String[]{"Платья", "Блузы и топы", "Свитеры", "Брюки", "Юбки"}
                : new String[]{"Сумки", "Украшения", "Очки"};
        for (String category : categories) {
            content.addView(categoryRow(category, view -> showProductListing(category, productsByCategory(section, category), true)));
        }
        root.addView(bottomNavigation());
    }

    private void showSale() {
        selectedTab = "catalog";
        List<Product> saleProducts = new ArrayList<>();
        for (Product product : products) {
            if (product.onSale) {
                saleProducts.add(product);
            }
        }
        if (saleProducts.size() > 7) {
            saleProducts = new ArrayList<>(saleProducts.subList(0, 7));
        }
        showProductListing("Специальные предложения", saleProducts, true);
    }

    private void showProductListing(String title, List<Product> sourceProducts, boolean showFilter) {
        enterScreen(() -> showProductListing(title, sourceProducts, showFilter));
        selectedTab = "catalog";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar(title, true, showFilter, view -> showFilters(title, sourceProducts)));
        content.addView(productGrid(sourceProducts, false));
        root.addView(bottomNavigation());
    }

    private void showFilters(String title, List<Product> sourceProducts) {
        enterScreen(() -> showFilters(title, sourceProducts));
        selectedTab = "";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Фильтры", true, false, null));

        RadioGroup sortGroup = new RadioGroup(this);
        sortGroup.setOrientation(RadioGroup.VERTICAL);
        sortGroup.addView(radio("По возрастанию цены", false));
        sortGroup.addView(radio("По убыванию цены", false));
        sortGroup.addView(radio("По новизне", true));
        sortGroup.addView(radio("По популярности", false));
        content.addView(sortGroup);

        Map<String, CheckBox> colorBoxes = new LinkedHashMap<>();
        Map<String, CheckBox> sectionBoxes = new LinkedHashMap<>();
        Map<String, CheckBox> materialBoxes = new LinkedHashMap<>();
        content.addView(filterDivider());
        addExpandableFilter(content, "Цвет", colorsFor(sourceProducts), colorBoxes, true);
        addExpandableFilter(content, "Раздел", categoriesFor(sourceProducts), sectionBoxes, false);
        addExpandableFilter(content, "Материал", materialsFor(sourceProducts), materialBoxes, false);
        content.addView(filterDivider());
        content.addView(sectionTitle("Цена"));
        EditText minPrice = underlinedInput("", "1999");
        EditText maxPrice = underlinedInput("", "23999");
        LinearLayout priceRow = new LinearLayout(this);
        priceRow.setGravity(Gravity.CENTER_VERTICAL);
        priceRow.addView(priceInputBlock("от", minPrice), new LinearLayout.LayoutParams(0, dp(68), 1));
        Space priceSpace = new Space(this);
        priceRow.addView(priceSpace, new LinearLayout.LayoutParams(dp(18), 1));
        priceRow.addView(priceInputBlock("до", maxPrice), new LinearLayout.LayoutParams(0, dp(68), 1));
        content.addView(priceRow);
        LinearLayout.LayoutParams applyParams = new LinearLayout.LayoutParams(match(), dp(50));
        applyParams.setMargins(0, dp(28), 0, dp(10));
        content.addView(primaryButton("Применить", view -> {
            List<Product> resultProducts = new ArrayList<>(sourceProducts);
            applyFilterBoxes(resultProducts, colorBoxes, "color");
            applyFilterBoxes(resultProducts, sectionBoxes, "category");
            applyFilterBoxes(resultProducts, materialBoxes, "material");
            applyPriceFilter(resultProducts, minPrice.getText().toString(), maxPrice.getText().toString());
            int checkedId = sortGroup.getCheckedRadioButtonId();
            RadioButton selectedSort = findViewById(checkedId);
            String sortText = selectedSort == null ? "" : selectedSort.getText().toString();
            sortProducts(resultProducts, sortText);
            showProductListing(title, resultProducts, true);
        }), applyParams);
    }

    private void showProduct(Product product) {
        enterScreen(() -> showProduct(product));
        selectedTab = "";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Карточка товара", true, false, null));

        FrameLayout imageHolder = new FrameLayout(this);
        imageHolder.setBackground(rounded(colorCard, dp(18)));
        ProductImageView imageView = new ProductImageView(this, product, colorCard);
        imageHolder.addView(imageView, new FrameLayout.LayoutParams(match(), match()));
        TextView imageCounter = text("1 / " + product.images.length, 13, colorText, true);
        int[] imageIndex = {0};
        if (product.images.length > 1) {
            imageCounter.setGravity(Gravity.CENTER);
            imageCounter.setBackground(rounded(Color.argb(225, 255, 255, 255), dp(16)));
            FrameLayout.LayoutParams counterParams = new FrameLayout.LayoutParams(dp(70), dp(34), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            counterParams.setMargins(0, 0, 0, dp(12));
            imageHolder.addView(imageCounter, counterParams);
            TextView previous = carouselButton("‹");
            TextView next = carouselButton("›");
            imageHolder.addView(previous, sideButtonParams(Gravity.LEFT));
            imageHolder.addView(next, sideButtonParams(Gravity.RIGHT));
            previous.setOnClickListener(view -> {
                imageIndex[0] = (imageIndex[0] + product.images.length - 1) % product.images.length;
                imageView.load(product.images[imageIndex[0]]);
                imageCounter.setText((imageIndex[0] + 1) + " / " + product.images.length);
            });
            next.setOnClickListener(view -> {
                imageIndex[0] = (imageIndex[0] + 1) % product.images.length;
                imageView.load(product.images[imageIndex[0]]);
                imageCounter.setText((imageIndex[0] + 1) + " / " + product.images.length);
            });
        }
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(match(), dp(360));
        imageParams.setMargins(0, dp(10), 0, dp(16));
        content.addView(imageHolder, imageParams);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.addView(text(product.name, 24, colorText, true), new LinearLayout.LayoutParams(0, wrap(), 1));
        titleRow.addView(favoriteButton(product));
        content.addView(titleRow);
        content.addView(text(rubles(product.price), 18, colorText, true));
        content.addView(text("Цвет: " + product.color + "   Материал: " + product.material, 14, colorMuted, false));

        String[] selectedSize = {"M"};
        if (!isAccessory(product)) {
            LinearLayout sizes = new LinearLayout(this);
            sizes.setGravity(Gravity.CENTER_VERTICAL);
            sizes.setPadding(0, dp(16), 0, dp(12));
            sizes.addView(text("Размер", 15, colorText, true));
            addSizeButton(sizes, "XS", selectedSize);
            addSizeButton(sizes, "S", selectedSize);
            addSizeButton(sizes, "M", selectedSize);
            addSizeButton(sizes, "L", selectedSize);
            content.addView(sizes);
        } else {
            selectedSize[0] = "";
        }

        content.addView(primaryButton("Добавить в корзину", view -> {
            addToCart(product, selectedSize[0]);
            showCart();
        }), new LinearLayout.LayoutParams(match(), dp(50)));
        content.addView(sectionTitle("Похожие товары"));
        content.addView(horizontalProducts(productsByCategory(product.section, product.category).subList(0, Math.min(8, productsByCategory(product.section, product.category).size()))));
        root.addView(bottomNavigation());
    }

    private void showCart() {
        enterScreen(() -> showCart());
        selectedTab = "cart";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Корзина", false, false, null));
        if (cart.isEmpty()) {
            content.addView(emptyState("Корзина пока пустая", "Добавьте товары из каталога"));
            content.addView(primaryButton("Перейти к покупкам", view -> showCatalog()), new LinearLayout.LayoutParams(match(), dp(50)));
        } else {
            int total = 0;
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Product product = getProduct(entry.getKey());
                int quantity = entry.getValue();
                total += product.price * quantity;
                content.addView(cartRow(product, quantity));
            }
            content.addView(text("Количество товаров: " + countCartItems(), 16, colorPinkDark, true));
            content.addView(summaryRow("Итого", rubles(total)));
            content.addView(primaryButton("Оформить заказ", view -> showCheckout()), buttonParams());
            content.addView(sectionTitle("Возможно, вам понравится"));
            content.addView(horizontalProducts(firstProducts(5)));
        }
        root.addView(bottomNavigation());
    }

    private void showCheckout() {
        enterScreen(() -> showCheckout());
        selectedTab = "";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Оформление заказа", true, false, null));
        EditText name = inputWithText("Имя", userProfile.name);
        EditText address = inputWithText("Адрес доставки", addresses.isEmpty() ? "" : addresses.get(0));
        EditText phone = inputWithText("Телефон", userProfile.phone);
        content.addView(name);
        content.addView(address);
        content.addView(phone);
        content.addView(sectionTitle("Способ оплаты"));
        RadioGroup paymentGroup = new RadioGroup(this);
        paymentGroup.setOrientation(RadioGroup.VERTICAL);
        RadioButton online = radio("Картой онлайн", true);
        RadioButton onDelivery = radio("При получении", false);
        paymentGroup.addView(online);
        paymentGroup.addView(onDelivery);
        content.addView(paymentGroup);

        CheckBox agreement = new CheckBox(this);
        agreement.setText("Согласна с условиями магазина");
        agreement.setTextColor(colorMuted);
        agreement.setTextSize(13);
        agreement.setButtonTintList(ColorStateList.valueOf(colorPink));
        content.addView(agreement);

        content.addView(primaryButton("Оформить заказ", view -> {
            if (cart.isEmpty()) {
                toast("Корзина пустая");
                return;
            }
            if (isBlank(name)) {
                toast("Введите имя");
                return;
            }
            if (address.getText().toString().trim().isEmpty()) {
                toast("Введите адрес доставки");
                return;
            }
            if (isBlank(phone)) {
                toast("Введите телефон");
                return;
            }
            if (!validPhone(phone)) {
                toast("В телефоне максимум 12 цифр");
                return;
            }
            if (!agreement.isChecked()) {
                toast("Подтвердите согласие с условиями");
                return;
            }
            int paymentId = paymentGroup.getCheckedRadioButtonId();
            RadioButton paymentButton = findViewById(paymentId);
            createOrder(address.getText().toString().trim(), paymentButton == null ? "Картой онлайн" : paymentButton.getText().toString());
            cart.clear();
            showThanks();
        }), new LinearLayout.LayoutParams(match(), dp(50)));
        root.addView(bottomNavigation());
    }

    private void showThanks() {
        enterScreen(() -> showThanks());
        selectedTab = "";
        FrameLayout screen = new FrameLayout(this);
        screen.setBackground(gradientBackground());
        setContentView(screen);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(28), dp(28), dp(28), dp(22));
        screen.addView(content, new FrameLayout.LayoutParams(match(), match()));
        content.addView(spacer(0, 1));
        TextView title = text("Спасибо\nза заказ!", 28, colorText, true);
        title.setGravity(Gravity.CENTER);
        content.addView(title, new LinearLayout.LayoutParams(match(), wrap()));
        content.addView(spacer(0, 1));
        content.addView(primaryButton("Продолжить покупки", view -> showHome()), new LinearLayout.LayoutParams(match(), dp(50)));
    }

    private void showAuthChoice() {
        enterScreen(() -> showAuthChoice());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.addView(spacer(dp(44), 0));
        TextView title = text("Вход или регистрация", 21, colorText, true);
        title.setGravity(Gravity.CENTER);
        content.addView(title);
        content.addView(textButton("Зарегистрироваться", view -> showRegister()));
        content.addView(secondaryButton("Войти", view -> showLogin()), new LinearLayout.LayoutParams(match(), dp(50)));
        root.addView(bottomNavigation());
    }

    private void showLogin() {
        enterScreen(() -> showLogin());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Авторизация", true, false, null));
        EditText login = inputWithText("Телефон или Email", userProfile.email);
        EditText password = inputWithText("Пароль", "");
        content.addView(login);
        content.addView(password);
        content.addView(primaryButton("Войти", view -> {
            if (isBlank(login) || isBlank(password)) {
                toast("Заполните телефон/email и пароль");
                return;
            }
            if (login.getText().toString().contains("@") && !validEmail(login)) {
                toast("Проверьте email");
                return;
            }
            showAccount();
        }), new LinearLayout.LayoutParams(match(), dp(50)));
        content.addView(textButton("Создать аккаунт", view -> showRegister()));
        root.addView(bottomNavigation());
    }

    private void showRegister() {
        enterScreen(() -> showRegister());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Регистрация", true, false, null));
        EditText name = inputWithText("ФИО", "");
        EditText phone = inputWithText("Телефон", "");
        EditText email = inputWithText("Email", "");
        EditText gender = inputWithText("Пол", "Женский");
        EditText birthday = inputWithText("Дата рождения", "");
        EditText city = inputWithText("Город", "Москва");
        EditText password = inputWithText("Пароль", "");
        applyProfileInputLimits(name, phone, email, gender, birthday, city);
        password.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
        content.addView(name);
        content.addView(phone);
        content.addView(email);
        content.addView(gender);
        content.addView(birthday);
        content.addView(city);
        content.addView(password);
        content.addView(primaryButton("Зарегистрироваться", view -> {
            if (anyBlank(name, phone, email, gender, birthday, city, password)) {
                toast("Заполните все поля регистрации");
                return;
            }
            if (!validPhone(phone) || !validEmail(email)) {
                toast("Проверьте телефон и email");
                return;
            }
            userProfile = new UserProfile(
                    name.getText().toString().trim(),
                    phone.getText().toString().trim(),
                    email.getText().toString().trim(),
                    gender.getText().toString().trim(),
                    birthday.getText().toString().trim(),
                    city.getText().toString().trim()
            );
            showAccount();
        }), new LinearLayout.LayoutParams(match(), dp(50)));
        root.addView(bottomNavigation());
    }

    private void showAccount() {
        enterScreen(() -> showAccount());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Профиль", false, false, null));
        LinearLayout profile = roundedRow(Color.WHITE);
        profile.setOnClickListener(view -> showProfileInfo());
        profile.addView(avatar(dp(46)));
        LinearLayout profileText = new LinearLayout(this);
        profileText.setOrientation(LinearLayout.VERTICAL);
        profileText.addView(text(userProfile.name, 17, colorText, true));
        profileText.addView(text(userProfile.phone + "  •  " + userProfile.city, 13, colorMuted, false));
        profile.addView(profileText, new LinearLayout.LayoutParams(0, wrap(), 1));
        profile.addView(text("›", 26, colorMuted, false));
        content.addView(profile);
        content.addView(discountCard());
        content.addView(categoryRow("Заказы", view -> showOrders()));
        content.addView(categoryRow("Адрес доставки", view -> showAddresses()));
        content.addView(exitRow("Выйти", view -> showAuthChoice()));
        root.addView(bottomNavigation());
    }

    private void showProfileInfo() {
        enterScreen(() -> showProfileInfo());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.addView(topBar("Данные пользователя", true, false, null));
        content.addView(avatar(dp(92)));
        content.addView(profileField("ФИО", userProfile.name));
        content.addView(profileField("Телефон", userProfile.phone));
        content.addView(profileField("Почта", userProfile.email));
        content.addView(profileField("Пол", userProfile.gender));
        content.addView(profileField("Дата рождения", userProfile.birthday));
        content.addView(profileField("Город", userProfile.city));
        content.addView(secondaryButton("Добавить фото", view -> pickAvatarPhoto()), buttonParams());
        content.addView(primaryButton("Редактировать данные", view -> showEditProfile()), buttonParams());
        content.addView(primaryButton("Выйти из аккаунта", view -> showAuthChoice()), buttonParams());
        root.addView(bottomNavigation());
    }

    private void showEditProfile() {
        enterScreen(() -> showEditProfile());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Редактировать профиль", true, false, null));
        EditText name = inputWithText("ФИО", userProfile.name);
        EditText phone = inputWithText("Телефон", userProfile.phone);
        EditText email = inputWithText("Почта", userProfile.email);
        EditText gender = inputWithText("Пол", userProfile.gender);
        EditText birthday = inputWithText("Дата рождения", userProfile.birthday);
        EditText city = inputWithText("Город", userProfile.city);
        applyProfileInputLimits(name, phone, email, gender, birthday, city);
        content.addView(name);
        content.addView(phone);
        content.addView(email);
        content.addView(gender);
        content.addView(birthday);
        content.addView(city);
        content.addView(primaryButton("Сохранить", view -> {
            if (anyBlank(name, phone, email, gender, birthday, city)) {
                toast("Заполните все данные профиля");
                return;
            }
            if (!validPhone(phone) || !validEmail(email)) {
                toast("Проверьте телефон и email");
                return;
            }
            userProfile = new UserProfile(
                    name.getText().toString().trim(),
                    phone.getText().toString().trim(),
                    email.getText().toString().trim(),
                    gender.getText().toString().trim(),
                    birthday.getText().toString().trim(),
                    city.getText().toString().trim()
            );
            showProfileInfo();
        }), buttonParams());
        root.addView(bottomNavigation());
    }

    private void showOrders() {
        enterScreen(() -> showOrders());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("История заказов", true, false, null));
        if (orders.isEmpty()) {
            content.addView(emptyState("Заказов пока нет", "После оформления покупки заказ появится здесь"));
        } else {
            for (Order order : orders) {
                content.addView(orderCard(order));
            }
        }
        root.addView(bottomNavigation());
    }

    private void showOrderDetails(Order order) {
        enterScreen(() -> showOrderDetails(order));
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Заказ №" + order.number, true, false, null));
        content.addView(profileField("Статус", "Оформлен"));
        content.addView(profileField("Дата", order.date));
        content.addView(profileField("Состав заказа", order.items));
        content.addView(profileField("Способ оплаты", order.payment));
        content.addView(profileField("Адрес доставки", order.address));
        content.addView(summaryRow("Итого", rubles(order.total)));
        root.addView(bottomNavigation());
    }

    private void showAddresses() {
        enterScreen(() -> showAddresses());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Адрес доставки", true, false, null));
        for (int index = 0; index < addresses.size(); index++) {
            content.addView(addressRow(addresses.get(index), index));
        }
        content.addView(primaryButton("Добавить адрес", view -> showAddAddress()), buttonParams());
        root.addView(bottomNavigation());
    }

    private void showAddAddress() {
        enterScreen(() -> showAddAddress());
        selectedTab = "account";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Добавить адрес", true, false, null));
        EditText title = addressInput("Название", "");
        EditText country = addressInput("Страна", "Россия");
        EditText city = addressInput("Город", userProfile.city);
        EditText zip = addressInput("Почтовый индекс", "");
        EditText street = addressInput("Улица", "");
        LinearLayout houseRow = new LinearLayout(this);
        EditText house = addressInput("Номер дома", "");
        EditText flat = addressInput("Квартира / офис", "");
        houseRow.addView(house, new LinearLayout.LayoutParams(0, dp(58), 1));
        Space houseSpace = new Space(this);
        houseRow.addView(houseSpace, new LinearLayout.LayoutParams(dp(12), 1));
        houseRow.addView(flat, new LinearLayout.LayoutParams(0, dp(58), 1));
        content.addView(title);
        content.addView(country);
        content.addView(city);
        content.addView(zip);
        content.addView(street);
        content.addView(houseRow);
        content.addView(primaryButton("Сохранить адрес", view -> {
            if (anyBlank(title, country, city, zip, street, house)) {
                toast("Заполните все обязательные поля адреса");
                return;
            }
            String newAddress = title.getText().toString().trim() + ": "
                    + country.getText().toString().trim() + ", "
                    + city.getText().toString().trim() + ", "
                    + street.getText().toString().trim() + ", дом "
                    + house.getText().toString().trim() + ", индекс "
                    + zip.getText().toString().trim();
            if (!flat.getText().toString().trim().isEmpty()) {
                newAddress += ", кв./офис " + flat.getText().toString().trim();
            }
            addresses.add(0, newAddress);
            showAddresses();
        }), buttonParams());
        root.addView(bottomNavigation());
    }

    private void showFavorites() {
        enterScreen(() -> showFavorites());
        selectedTab = "favorite";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Избранное", true, false, null));
        if (favorites.isEmpty()) {
            content.addView(emptyState("В избранном пусто", "Нажмите сердечко на товаре"));
        } else {
            List<Product> favoriteProducts = new ArrayList<>();
            for (Integer productId : favorites) {
                favoriteProducts.add(getProduct(productId));
            }
            content.addView(productGrid(favoriteProducts, false));
        }
        root.addView(bottomNavigation());
    }

    private void showStores() {
        enterScreen(() -> showStores());
        selectedTab = "catalog";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Наши магазины", true, false, null));
        content.addView(categoryRow(selectedCity, view -> showCityChooser()));
        addStoreIfVisible(content, "Москва", "ТРЦ «Европейский»", "Площадь Киевского Вокзала, 2, 2 этаж", "23:00");
        addStoreIfVisible(content, "Москва", "ТРЦ «Павелецкая Плаза»", "Павелецкая площадь, дом 3, -1 этаж", "22:00");
        addStoreIfVisible(content, "Санкт-Петербург", "ТРЦ «Галерея»", "Лиговский проспект, 30А, 2 этаж", "22:00");
        addStoreIfVisible(content, "Казань", "ТРЦ KazanMall", "Павлюхина, 91, 1 этаж", "22:00");
        addStoreIfVisible(content, "Краснодар", "ТРЦ «Галерея Краснодар»", "ул. В. Головатого, 313, 2 этаж", "22:00");
        root.addView(bottomNavigation());
    }

    private void showCityChooser() {
        enterScreen(() -> showCityChooser());
        selectedTab = "catalog";
        setRoot();
        LinearLayout content = scrollContent();
        content.addView(topBar("Выберите город", true, false, null));
        for (String city : new String[]{"Все", "Москва", "Санкт-Петербург", "Казань", "Краснодар"}) {
            content.addView(categoryRow(city, view -> {
                selectedCity = ((TextView) ((LinearLayout) view).getChildAt(0)).getText().toString();
                showStores();
            }));
        }
        root.addView(bottomNavigation());
    }

    private LinearLayout pageContent() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(22), dp(22), dp(22));
        return content;
    }

    private View topBar(String title, boolean showBack, boolean showFilter, View.OnClickListener filterListener) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(0, 0, 0, dp(18));
        if (showBack) {
            TextView back = text("‹", 34, colorText, false);
            back.setGravity(Gravity.CENTER);
            back.setOnClickListener(view -> goBack());
            bar.addView(back, new LinearLayout.LayoutParams(dp(40), dp(44)));
        }
        TextView titleView = text(title, 20, colorText, false);
        titleView.setGravity(Gravity.CENTER);
        bar.addView(titleView, new LinearLayout.LayoutParams(0, wrap(), 1));
        if (showFilter) {
            TextView filter = roundIcon("≛", 24);
            filter.setOnClickListener(filterListener);
            bar.addView(filter, new LinearLayout.LayoutParams(dp(42), dp(42)));
        } else {
            bar.addView(new Space(this), new LinearLayout.LayoutParams(showBack ? dp(40) : 0, 1));
        }
        return bar;
    }

    private View sectionHeader(String title, String action, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(title, 22, colorPinkDark, true), new LinearLayout.LayoutParams(0, wrap(), 1));
        TextView actionView = text(action, 13, colorMuted, false);
        actionView.setOnClickListener(listener);
        row.addView(actionView);
        return row;
    }

    private View sectionTitle(String title) {
        TextView titleView = text(title, 20, colorText, false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), wrap());
        params.setMargins(0, dp(20), 0, dp(10));
        titleView.setLayoutParams(params);
        return titleView;
    }

    private EditText searchInput(String hint) {
        EditText search = new EditText(this);
        search.setHint(hint);
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        search.setBackground(stroked(Color.WHITE, colorLine, dp(22)));
        return search;
    }

    private View horizontalProducts(List<Product> productList) {
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        horizontalScrollView.addView(row);
        for (Product product : productList) {
            LinearLayout card = productCard(product, dp(160));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(148), wrap());
            params.setMargins(0, dp(8), dp(12), dp(8));
            row.addView(card, params);
        }
        return horizontalScrollView;
    }

    private View productGrid(List<Product> productList, boolean compact) {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        for (Product product : productList) {
            LinearLayout card = productCard(product, compact ? dp(145) : dp(176));
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(dp(4), dp(8), dp(4), dp(10));
            grid.addView(card, params);
        }
        return grid;
    }

    private LinearLayout productCard(Product product, int imageHeight) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(8), dp(8), dp(8), dp(10));
        card.setBackground(rounded(Color.WHITE, dp(12)));
        card.setOnClickListener(view -> showProduct(product));
        FrameLayout imageFrame = new FrameLayout(this);
        imageFrame.setBackground(rounded(colorCard, dp(12)));
        imageFrame.addView(new ProductImageView(this, product, colorCard), new FrameLayout.LayoutParams(match(), match()));
        if (product.onSale) {
            TextView saleBadge = text("-20%", 12, Color.WHITE, true);
            saleBadge.setGravity(Gravity.CENTER);
            saleBadge.setBackground(rounded(colorPinkDark, dp(14)));
            FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(dp(52), dp(28), Gravity.TOP | Gravity.LEFT);
            badgeParams.setMargins(dp(6), dp(6), 0, 0);
            imageFrame.addView(saleBadge, badgeParams);
        }
        TextView heart = text(favorites.contains(product.id) ? "♥" : "♡", 22, colorPinkDark, true);
        heart.setGravity(Gravity.CENTER);
        heart.setBackground(rounded(Color.argb(232, 255, 255, 255), dp(17)));
        heart.setOnClickListener(view -> {
            toggleFavorite(product);
            if ("favorite".equals(selectedTab)) {
                showFavorites();
            } else {
                heart.setText(favorites.contains(product.id) ? "♥" : "♡");
            }
        });
        FrameLayout.LayoutParams heartParams = new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.TOP | Gravity.RIGHT);
        heartParams.setMargins(0, dp(6), dp(6), 0);
        imageFrame.addView(heart, heartParams);
        card.addView(imageFrame, new LinearLayout.LayoutParams(match(), imageHeight));
        card.addView(text(product.name, 13, colorText, false));
        card.addView(text(rubles(product.price), 13, colorText, true));
        return card;
    }

    private View categoryRow(String title, View.OnClickListener listener) {
        return categoryRow(title, colorText, listener);
    }

    private View categoryRow(String title, int titleColor, View.OnClickListener listener) {
        LinearLayout row = roundedRow(Color.WHITE);
        row.setOnClickListener(listener);
        row.addView(text(title, 18, titleColor, false), new LinearLayout.LayoutParams(0, wrap(), 1));
        row.addView(text("›", 26, colorMuted, false));
        return row;
    }

    private View exitRow(String title, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));
        row.setOnClickListener(listener);
        row.addView(text(title, 18, colorPinkDark, true), new LinearLayout.LayoutParams(0, wrap(), 1));
        row.addView(text("›", 26, colorPinkDark, false));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), wrap());
        params.setMargins(0, dp(8), 0, dp(8));
        row.setLayoutParams(params);
        return row;
    }

    private LinearLayout roundedRow(int color) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));
        row.setBackground(stroked(color, colorLine, dp(14)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), wrap());
        params.setMargins(0, dp(6), 0, dp(8));
        row.setLayoutParams(params);
        return row;
    }

    private View filterDivider() {
        View divider = new View(this);
        divider.setBackgroundColor(colorLine);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), dp(1));
        params.setMargins(0, dp(22), 0, dp(16));
        divider.setLayoutParams(params);
        return divider;
    }

    private RadioButton radio(String title, boolean checked) {
        RadioButton radioButton = new RadioButton(this);
        radioButton.setText(title);
        radioButton.setId(View.generateViewId());
        radioButton.setTextSize(18);
        radioButton.setTextColor(colorText);
        radioButton.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        radioButton.setButtonTintList(ColorStateList.valueOf(Color.BLACK));
        radioButton.setChecked(checked);
        radioButton.setPadding(0, dp(8), 0, dp(8));
        return radioButton;
    }

    private View filterSectionHeader(String title, boolean expanded) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(title, 18, colorText, false), new LinearLayout.LayoutParams(0, dp(44), 1));
        row.addView(text(expanded ? "⌄" : "›", 24, colorMuted, false));
        return row;
    }

    private void addExpandableFilter(LinearLayout content, String title, List<String> values, Map<String, CheckBox> boxes, boolean withColor) {
        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setVisibility(View.GONE);
        LinearLayout header = (LinearLayout) filterSectionHeader(title, false);
        TextView arrow = (TextView) header.getChildAt(1);
        header.setOnClickListener(view -> {
            boolean expanded = options.getVisibility() == View.VISIBLE;
            options.setVisibility(expanded ? View.GONE : View.VISIBLE);
            arrow.setText(expanded ? "›" : "⌄");
        });
        content.addView(header);
        for (String value : values) {
            if (withColor) {
                addColorFilter(options, value, colorFor(value), boxes);
            } else {
                addPlainFilter(options, value, boxes);
            }
        }
        content.addView(options);
    }

    private void addPlainFilter(LinearLayout content, String title, Map<String, CheckBox> boxes) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        CheckBox checkBox = new CheckBox(this);
        checkBox.setButtonTintList(ColorStateList.valueOf(colorPinkDark));
        row.addView(checkBox, new LinearLayout.LayoutParams(dp(44), dp(44)));
        row.addView(text(title, 18, colorText, false), new LinearLayout.LayoutParams(0, wrap(), 1));
        boxes.put(title, checkBox);
        content.addView(row);
    }

    private void addColorFilter(LinearLayout content, String title, int color, Map<String, CheckBox> boxes) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        CheckBox checkBox = new CheckBox(this);
        checkBox.setButtonTintList(ColorStateList.valueOf(colorPinkDark));
        row.addView(checkBox, new LinearLayout.LayoutParams(dp(44), dp(44)));
        row.addView(text(title, 18, colorText, false), new LinearLayout.LayoutParams(0, wrap(), 1));
        View swatch = new View(this);
        swatch.setBackground(stroked(color, color == Color.WHITE ? colorLine : color, dp(16)));
        row.addView(swatch, new LinearLayout.LayoutParams(dp(34), dp(34)));
        boxes.put(title, checkBox);
        content.addView(row);
    }

    private View priceInputBlock(String label, EditText input) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(text(label, 13, colorMuted, false));
        box.addView(input, new LinearLayout.LayoutParams(match(), dp(42)));
        return box;
    }

    private View cartRow(Product product, int quantity) {
        LinearLayout row = roundedRow(Color.WHITE);
        row.setPadding(dp(10), dp(10), dp(10), dp(10));
        row.addView(new ProductImageView(this, product, colorCard), new LinearLayout.LayoutParams(dp(88), dp(116)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(12), 0, dp(8), 0);
        texts.addView(text(product.name, 15, colorText, true));
        texts.addView(text("Цвет: " + product.color, 12, colorMuted, false));
        if (!isAccessory(product)) {
            texts.addView(text("Размер: " + (cartSizes.containsKey(product.id) ? cartSizes.get(product.id) : "M"), 12, colorMuted, false));
        }
        texts.addView(text("Кол-во: " + quantity, 12, colorMuted, false));
        texts.addView(text(rubles(product.price * quantity), 16, colorText, true));
        row.addView(texts, new LinearLayout.LayoutParams(0, wrap(), 1));
        TextView remove = text("×", 26, colorMuted, false);
        remove.setGravity(Gravity.CENTER);
        remove.setOnClickListener(view -> {
            cart.remove(product.id);
            cartSizes.remove(product.id);
            showCart();
        });
        row.addView(remove, new LinearLayout.LayoutParams(dp(36), dp(36)));
        return row;
    }

    private View summaryRow(String label, String value) {
        LinearLayout row = roundedRow(colorSoft);
        row.addView(text(label, 18, colorText, true), new LinearLayout.LayoutParams(0, wrap(), 1));
        row.addView(text(value, 18, colorText, true));
        return row;
    }

    private View emptyState(String title, String subtitle) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(18), dp(42), dp(18), dp(42));
        box.setBackground(rounded(colorSoft, dp(18)));
        box.addView(text(title, 20, colorText, true));
        box.addView(text(subtitle, 14, colorMuted, false));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), wrap());
        params.setMargins(0, dp(18), 0, dp(18));
        box.setLayoutParams(params);
        return box;
    }

    private View notificationCard(String title, String body) {
        LinearLayout card = roundedRow(colorSoft);
        card.setOrientation(LinearLayout.VERTICAL);
        card.addView(text(title, 17, colorText, true));
        card.addView(text(body, 14, colorMuted, false));
        return card;
    }

    private View discountCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(22), dp(18), dp(22), dp(18));
        GradientDrawable cardBackground = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{colorPink, colorPeach});
        cardBackground.setCornerRadius(dp(18));
        card.setBackground(cardBackground);
        card.setClipToOutline(false);
        card.setOnClickListener(view -> showDiscountQr());
        card.addView(text("CLOTHES SHOP", 14, Color.WHITE, true));
        card.addView(text("скидочная карта", 13, Color.WHITE, false));
        TextView percent = text("25%", 38, Color.WHITE, true);
        percent.setGravity(Gravity.RIGHT);
        card.addView(percent, new LinearLayout.LayoutParams(match(), wrap()));
        card.addView(text("0000 1284 5509 2026", 15, Color.WHITE, false));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), dp(170));
        params.setMargins(0, dp(16), 0, dp(16));
        card.setLayoutParams(params);
        return card;
    }

    private void showDiscountQr() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(24), dp(20), dp(24), dp(20));
        box.addView(text("Скидочная карта", 20, colorText, true));
        QrCodeView qrCodeView = new QrCodeView(this);
        LinearLayout.LayoutParams qrParams = new LinearLayout.LayoutParams(dp(190), dp(190));
        qrParams.setMargins(0, dp(14), 0, dp(8));
        box.addView(qrCodeView, qrParams);
        TextView number = text("0000 1284 5509 2026", 14, colorMuted, false);
        number.setGravity(Gravity.CENTER);
        box.addView(number);
        new AlertDialog.Builder(this)
                .setView(box)
                .setPositiveButton("Закрыть", null)
                .show();
    }

    private View profileField(String label, String value) {
        LinearLayout field = roundedRow(Color.WHITE);
        field.setOrientation(LinearLayout.VERTICAL);
        field.addView(text(label, 13, colorMuted, false));
        field.addView(text(value, 17, colorText, false));
        return field;
    }

    private View addressRow(String address, int index) {
        LinearLayout row = roundedRow(Color.WHITE);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text("Адрес", 13, colorMuted, false));
        texts.addView(text(address, 17, colorText, false));
        row.addView(texts, new LinearLayout.LayoutParams(0, wrap(), 1));
        TextView delete = text("Удалить", 14, colorPinkDark, true);
        delete.setGravity(Gravity.CENTER);
        delete.setOnClickListener(view -> {
            if (index >= 0 && index < addresses.size()) {
                addresses.remove(index);
                showAddresses();
            }
        });
        row.addView(delete);
        return row;
    }

    private View orderCard(Order order) {
        LinearLayout card = roundedRow(Color.WHITE);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setOnClickListener(view -> showOrderDetails(order));
        card.addView(text("Заказ №" + order.number, 18, colorText, true));
        card.addView(text(order.date + "  •  " + rubles(order.total), 14, colorMuted, false));
        card.addView(text(order.items, 14, colorText, false));
        card.addView(text("Адрес: " + order.address, 13, colorMuted, false));
        return card;
    }

    private void addStoreIfVisible(LinearLayout content, String city, String name, String address, String closesAt) {
        if ("Все".equals(selectedCity) || city.equals(selectedCity)) {
            content.addView(storeRow(name, address + ", " + city, closesAt));
        }
    }

    private View storeRow(String name, String address, String closesAt) {
        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, dp(18), 0, dp(18));
        row.setGravity(Gravity.TOP);
        ImageView image = new ImageView(this);
        int shopId = getResources().getIdentifier("shop", "drawable", getPackageName());
        if (shopId != 0) {
            image.setImageResource(shopId);
        }
        image.setPadding(dp(10), dp(10), dp(10), dp(10));
        image.setBackground(rounded(colorSoft, dp(14)));
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        row.addView(image, new LinearLayout.LayoutParams(dp(112), dp(150)));
        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setPadding(dp(16), 0, 0, 0);
        textColumn.addView(text(name, 18, colorText, false));
        textColumn.addView(text(address, 16, colorText, false));
        textColumn.addView(text("• Сейчас открыто, закроется в " + closesAt, 15, Color.rgb(91, 176, 119), false));
        row.addView(textColumn, new LinearLayout.LayoutParams(0, wrap(), 1));
        return row;
    }

    private View bottomNavigation() {
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        nav.setBackgroundColor(Color.WHITE);
        nav.addView(navIcon("home", "home", view -> showHome()), new LinearLayout.LayoutParams(0, dp(62), 1));
        nav.addView(navIcon("favorite", "favorite", view -> showFavorites()), new LinearLayout.LayoutParams(0, dp(62), 1));
        nav.addView(navIcon("catalog", "catalog", view -> showCatalog()), new LinearLayout.LayoutParams(0, dp(62), 1));
        nav.addView(navIcon("profile", "account", view -> showAccount()), new LinearLayout.LayoutParams(0, dp(62), 1));
        nav.addView(navIcon("cart", "cart", view -> showCart()), new LinearLayout.LayoutParams(0, dp(62), 1));
        return nav;
    }

    private View navIcon(String drawableName, String tab, View.OnClickListener listener) {
        ImageView item = new ImageView(this);
        int resourceId = getResources().getIdentifier(drawableName, "drawable", getPackageName());
        if (resourceId != 0) {
            item.setImageResource(resourceId);
        }
        item.setColorFilter(selectedTab.equals(tab) ? colorPinkDark : colorMuted);
        item.setPadding(dp(13), dp(13), dp(13), dp(13));
        item.setBackground(rounded(selectedTab.equals(tab) ? colorSoft : Color.WHITE, dp(18)));
        item.setOnClickListener(listener);
        return item;
    }

    private TextView roundIcon(String icon, int size) {
        TextView view = text(icon, size, colorText, false);
        view.setGravity(Gravity.CENTER);
        view.setBackground(stroked(Color.WHITE, colorLine, dp(22)));
        return view;
    }

    private FrameLayout.LayoutParams sideButtonParams(int gravity) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dp(44), dp(44), gravity | Gravity.CENTER_VERTICAL);
        params.setMargins(dp(10), 0, dp(10), 0);
        return params;
    }

    private TextView carouselButton(String label) {
        TextView button = text(label, 34, colorText, false);
        button.setGravity(Gravity.CENTER);
        button.setBackground(rounded(Color.argb(210, 255, 255, 255), dp(22)));
        return button;
    }

    private View favoriteButton(Product product) {
        TextView button = text(favorites.contains(product.id) ? "♥" : "♡", 30, colorPinkDark, true);
        button.setGravity(Gravity.CENTER);
        button.setOnClickListener(view -> {
            toggleFavorite(product);
            button.setText(favorites.contains(product.id) ? "♥" : "♡");
        });
        return button;
    }

    private View avatar(int size) {
        AvatarView avatar = new AvatarView(this, size, avatarBitmap, userProfile.name, colorPink);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMargins(0, 0, dp(12), 0);
        avatar.setLayoutParams(params);
        return avatar;
    }

    private void pickAvatarPhoto() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> permissions = new ArrayList<>();
            if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.CAMERA);
            }
            String galleryPermission = Build.VERSION.SDK_INT >= 33 ? Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
            if (checkSelfPermission(galleryPermission) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(galleryPermission);
            }
            if (!permissions.isEmpty()) {
                requestPermissions(permissions.toArray(new String[0]), 501);
                return;
            }
        }
        openAvatarChooser();
    }

    private void openAvatarChooser() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        Intent chooser = Intent.createChooser(galleryIntent, "Выберите фото профиля");
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cameraIntent});
        try {
            startActivityForResult(chooser, 700);
        } catch (Exception ignored) {
            toast("На устройстве нет приложения для выбора фото");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 501) {
            openAvatarChooser();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 700 && resultCode == RESULT_OK && data != null) {
            try {
                if (data.getData() != null) {
                    Uri uri = data.getData();
                    InputStream stream = getContentResolver().openInputStream(uri);
                    avatarBitmap = BitmapFactory.decodeStream(stream);
                    if (stream != null) {
                        stream.close();
                    }
                } else if (data.getExtras() != null && data.getExtras().get("data") instanceof Bitmap) {
                    avatarBitmap = (Bitmap) data.getExtras().get("data");
                }
                showProfileInfo();
            } catch (Exception ignored) {
                toast("Не удалось установить фото");
            }
        }
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(color);
        textView.setIncludeFontPadding(true);
        textView.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif-light", Typeface.NORMAL));
        return textView;
    }

    private Button primaryButton(String label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setBackground(rounded(colorPink, dp(24)));
        button.setOnClickListener(listener);
        return button;
    }

    private Button secondaryButton(String label, View.OnClickListener listener) {
        Button button = primaryButton(label, listener);
        button.setTextColor(colorPinkDark);
        button.setBackground(stroked(Color.WHITE, colorPink, dp(24)));
        return button;
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), dp(50));
        params.setMargins(0, dp(8), 0, dp(8));
        return params;
    }

    private TextView textButton(String label, View.OnClickListener listener) {
        TextView button = text(label, 16, colorPinkDark, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(0, dp(18), 0, dp(18));
        button.setOnClickListener(listener);
        return button;
    }

    private EditText inputWithText(String hint, String value) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(value);
        input.setTextSize(15);
        input.setSingleLine(true);
        input.setPadding(dp(14), 0, dp(14), 0);
        input.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        input.setBackground(stroked(Color.WHITE, colorLine, dp(4)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), dp(50));
        params.setMargins(0, dp(8), 0, dp(8));
        input.setLayoutParams(params);
        return input;
    }

    private void applyProfileInputLimits(EditText name, EditText phone, EditText email, EditText gender, EditText birthday, EditText city) {
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});
        phone.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        email.setFilters(new InputFilter[]{new InputFilter.LengthFilter(45)});
        gender.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        birthday.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});
        city.setFilters(new InputFilter[]{new InputFilter.LengthFilter(30)});
        birthday.addTextChangedListener(new TextWatcher() {
            private boolean editing;

            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editing) {
                    return;
                }
                editing = true;
                String digits = editable.toString().replaceAll("[^0-9]", "");
                if (digits.length() > 8) {
                    digits = digits.substring(0, 8);
                }
                StringBuilder formatted = new StringBuilder();
                for (int index = 0; index < digits.length(); index++) {
                    if (index == 2 || index == 4) {
                        formatted.append('.');
                    }
                    formatted.append(digits.charAt(index));
                }
                birthday.setText(formatted.toString());
                birthday.setSelection(birthday.getText().length());
                editing = false;
            }
        });
    }

    private EditText addressInput(String hint, String value) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(value);
        input.setTextSize(18);
        input.setSingleLine(true);
        input.setPadding(0, 0, 0, 0);
        input.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        input.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(match(), dp(70));
        params.setMargins(0, dp(10), 0, dp(10));
        input.setLayoutParams(params);
        return input;
    }

    private EditText underlinedInput(String hint, String value) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(value);
        input.setTextSize(18);
        input.setSingleLine(true);
        input.setPadding(0, 0, 0, 0);
        input.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        GradientDrawable underline = new GradientDrawable();
        underline.setColor(Color.TRANSPARENT);
        underline.setStroke(dp(1), colorLine);
        input.setBackground(underline);
        return input;
    }

    private void addSizeButton(LinearLayout row, String label, String[] selectedSize) {
        TextView button = text(label, 13, colorText, true);
        button.setGravity(Gravity.CENTER);
        if (label.equals(selectedSize[0])) {
            button.setBackground(rounded(colorPink, dp(16)));
            button.setTextColor(Color.WHITE);
        } else {
            button.setBackground(stroked(Color.WHITE, colorLine, dp(16)));
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(44), dp(36));
        params.setMargins(dp(10), 0, 0, 0);
        row.addView(button, params);
        button.setOnClickListener(view -> {
            for (int index = 0; index < row.getChildCount(); index++) {
                View child = row.getChildAt(index);
                if (child instanceof TextView && child != row.getChildAt(0)) {
                    child.setBackground(stroked(Color.WHITE, colorLine, dp(16)));
                    ((TextView) child).setTextColor(colorText);
                }
            }
            selectedSize[0] = label;
            button.setBackground(rounded(colorPink, dp(16)));
            button.setTextColor(Color.WHITE);
        });
    }

    private View spacer(int height, int weight) {
        Space space = new Space(this);
        if (weight > 0) {
            space.setLayoutParams(new LinearLayout.LayoutParams(1, 0, weight));
        } else {
            space.setLayoutParams(new LinearLayout.LayoutParams(1, height));
        }
        return space;
    }

    private GradientDrawable gradientBackground() {
        return new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(255, 255, 255), Color.rgb(238, 139, 195), Color.rgb(255, 225, 188)}
        );
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private GradientDrawable stroked(int color, int stroke, int radius) {
        GradientDrawable drawable = rounded(color, radius);
        drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private void sortProducts(List<Product> resultProducts, String sortText) {
        if (sortText.contains("возрастанию")) {
            Collections.sort(resultProducts, (first, second) -> first.price - second.price);
        } else if (sortText.contains("убыванию")) {
            Collections.sort(resultProducts, (first, second) -> second.price - first.price);
        } else if (sortText.contains("популярности")) {
            Collections.sort(resultProducts, (first, second) -> second.popularity - first.popularity);
        } else {
            Collections.sort(resultProducts, (first, second) -> second.id - first.id);
        }
    }

    private List<String> colorsFor(List<Product> sourceProducts) {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (Product product : sourceProducts) {
            values.add(capitalize(product.color));
        }
        return new ArrayList<>(values);
    }

    private List<String> categoriesFor(List<Product> sourceProducts) {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (Product product : sourceProducts) {
            values.add(product.category);
        }
        return new ArrayList<>(values);
    }

    private List<String> materialsFor(List<Product> sourceProducts) {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (Product product : sourceProducts) {
            values.add(product.material);
        }
        return new ArrayList<>(values);
    }

    private void applyFilterBoxes(List<Product> resultProducts, Map<String, CheckBox> boxes, String field) {
        LinkedHashSet<String> selected = new LinkedHashSet<>();
        for (Map.Entry<String, CheckBox> entry : boxes.entrySet()) {
            if (entry.getValue().isChecked()) {
                selected.add(entry.getKey().toLowerCase(Locale.ROOT));
            }
        }
        if (selected.isEmpty()) {
            return;
        }
        for (int index = resultProducts.size() - 1; index >= 0; index--) {
            Product product = resultProducts.get(index);
            String value;
            if ("color".equals(field)) {
                value = product.color;
            } else if ("category".equals(field)) {
                value = product.category;
            } else {
                value = product.material;
            }
            if (!selected.contains(value.toLowerCase(Locale.ROOT))) {
                resultProducts.remove(index);
            }
        }
    }

    private void applyPriceFilter(List<Product> resultProducts, String minValue, String maxValue) {
        int minPrice = parsePrice(minValue, 0);
        int maxPrice = parsePrice(maxValue, Integer.MAX_VALUE);
        for (int index = resultProducts.size() - 1; index >= 0; index--) {
            Product product = resultProducts.get(index);
            if (product.price < minPrice || product.price > maxPrice) {
                resultProducts.remove(index);
            }
        }
    }

    private int parsePrice(String value, int fallback) {
        try {
            String digits = value.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? fallback : Integer.parseInt(digits);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private int colorFor(String name) {
        String value = name.toLowerCase(Locale.ROOT);
        if (value.contains("роз")) return Color.rgb(244, 147, 202);
        if (value.contains("беж")) return Color.rgb(229, 214, 193);
        if (value.contains("мол")) return Color.rgb(250, 247, 239);
        if (value.contains("бел")) return Color.WHITE;
        if (value.contains("чер")) return Color.BLACK;
        if (value.contains("крас")) return Color.rgb(232, 83, 88);
        if (value.contains("сер")) return Color.rgb(160, 166, 176);
        if (value.contains("зелен")) return Color.rgb(105, 166, 123);
        if (value.contains("корич")) return Color.rgb(92, 53, 12);
        if (value.contains("желт") || value.contains("золот")) return Color.rgb(241, 200, 93);
        if (value.contains("син")) return Color.rgb(105, 148, 210);
        if (value.contains("проз")) return Color.rgb(245, 245, 245);
        return colorPeach;
    }

    private String capitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private void addToCart(Product product, String size) {
        int quantity = cart.containsKey(product.id) ? cart.get(product.id) : 0;
        cart.put(product.id, quantity + 1);
        cartSizes.put(product.id, size);
        toast(product.name + " добавлен в корзину");
    }

    private void toggleFavorite(Product product) {
        if (favorites.contains(product.id)) {
            favorites.remove(product.id);
            toast("Удалено из избранного");
        } else {
            favorites.add(product.id);
            toast("Добавлено в избранное");
        }
    }

    private void createOrder(String address, String payment) {
        int total = 0;
        StringBuilder items = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product product = getProduct(entry.getKey());
            int quantity = entry.getValue();
            total += product.price * quantity;
            if (items.length() > 0) {
                items.append(", ");
            }
            items.append(product.name).append(" x").append(quantity);
        }
        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date());
        orders.add(0, new Order(1000 + orders.size() + 1, date, items.toString(), total, address, payment));
        if (!addresses.contains(address)) {
            addresses.add(0, address);
        }
    }

    private int countCartItems() {
        int count = 0;
        for (Integer quantity : cart.values()) {
            count += quantity;
        }
        return count;
    }

    private List<Product> firstProducts(int count) {
        return new ArrayList<>(products.subList(0, Math.min(count, products.size())));
    }

    private List<Product> productsByCategory(String section, String category) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (product.section.equals(section) && product.category.equals(category)) {
                result.add(product);
            }
        }
        return result;
    }

    private List<Product> searchProducts(String query) {
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            String searchable = (product.name + " " + product.section + " " + product.category + " " + product.color).toLowerCase(Locale.ROOT);
            if (searchable.contains(query)) {
                result.add(product);
            }
        }
        return result;
    }

    private Product getProduct(int id) {
        for (Product product : products) {
            if (product.id == id) {
                return product;
            }
        }
        return products.get(0);
    }

    private String rubles(int value) {
        return String.format(Locale.ROOT, "%,d ₽", value).replace(",", " ");
    }

    private boolean isBlank(EditText input) {
        return input.getText().toString().trim().isEmpty();
    }

    private boolean anyBlank(EditText... inputs) {
        for (EditText input : inputs) {
            if (isBlank(input)) {
                return true;
            }
        }
        return false;
    }

    private boolean validPhone(EditText input) {
        String value = input.getText().toString().trim();
        String digits = value.replaceAll("[^0-9]", "");
        return digits.length() > 0 && digits.length() <= 12 && value.matches("[+0-9 -]+");
    }

    private boolean validEmail(EditText input) {
        String value = input.getText().toString().trim().toLowerCase(Locale.ROOT);
        return value.contains("@") && (value.endsWith("@gmail.com") || value.endsWith("@mail.ru") || value.endsWith("@yandex.ru") || value.endsWith("@icloud.com") || value.endsWith("@bk.ru"));
    }

    private boolean isAccessory(Product product) {
        return "Аксессуары".equals(product.section);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int match() {
        return ViewGroup.LayoutParams.MATCH_PARENT;
    }

    private int wrap() {
        return ViewGroup.LayoutParams.WRAP_CONTENT;
    }

    @Override
    public void onBackPressed() {
        goBack();
    }
}
