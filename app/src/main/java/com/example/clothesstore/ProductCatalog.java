package com.example.clothesstore;

import java.util.ArrayList;
import java.util.List;

class ProductCatalog {
    private static final String[] dressColors = {"желтый", "зеленый", "молочный", "белый", "белый", "белый", "белый", "розовый", "розовый"};
    private static final String[] topColors = {"черный", "голубой", "розовый", "зеленый", "черный", "голубой", "желтый", "желтый", "белый"};
    private static final String[] sweaterColors = {"коричневый", "красный", "коричневый", "красный", "белый", "розовый", "черный", "зеленый", "коричневый"};
    private static final String[] pantsColors = {"черный", "коричневый", "красный", "коричневый", "молочный"};
    private static final String[] skirtColors = {"белый", "черный", "белый", "бежевый", "розовый"};
    private static final String[] bagColors = {"розовый", "коричневый", "коричневый", "бежевый", "черный", "красный", "коричневый", "коричневый", "молочный"};
    private static final String[] jewelryColors = {"красный", "серебристый", "золотой", "белый", "золотой", "разноцветный", "серебристый", "золотой", "золотой"};
    private static final String[] glassesColors = {"черный", "черный", "коричневый", "бежевый", "коричневый", "прозрачный", "черный", "коричневый", "черный"};

    private final List<Product> products = new ArrayList<>();

    List<Product> createProducts() {
        add("Одежда", "Платья", new String[]{"Платье в горошек", "Платье макси", "Платье макси в горошек", "Платье макси с накидкой", "Летнее платье", "Платье миди", "Платье миди с цветами", "Платье с кардиганом", "Летнее платье на бретелях"}, "dress", "dress", 9);
        add("Одежда", "Блузы и топы", new String[]{"Топ в горошек", "Атласная блуза", "Топ с завязками", "Топ с объемными рукавами", "Топ на бретелях", "Блуза из атласа", "Топ кремовый", "Топ на завязках", "Топ вечерний"}, "top", "blouse", 9);
        add("Одежда", "Свитеры", new String[]{"Свитер с принтом", "Красный свитер", "Джемпер с воротом", "Свободный свитер с воротником поло на молнии", "Белый свитер", "Розовый свитер", "Черный свитер", "Свободный свитер с высоким воротом", "Приталенный свитер"}, "sweater", "sweater", 9);
        add("Одежда", "Брюки", new String[]{"Брюки свободного кроя", "Свободные брюки", "Спортивные брюки", "Спортивные брюки с лампасами", "Светлые брюки с принтом"}, "pants", "trousers", 5);
        add("Одежда", "Юбки", new String[]{"Юбка макси соборками", "Юбка сатиновая", "Юбка в горошек", "Юбка макси с принтом", "Юбка-баллон миди"}, "skirt", "skirt", 5);
        add("Аксессуары", "Сумки", new String[]{"Розовая сумка", "Сумка мягкой формы", "Трапецевидная сумка", "Сумка молочная", "Сумка с цепью", "Сумка бакет с длинными ручками", "Прямоугольная сумка", "Сумка бакет с длинными ручками", "Сумка с короткими ручками"}, "bag", "bag", 9);
        add("Аксессуары", "Украшения", new String[]{"Серьги ягоды", "Серьги", "Колье клевер", "Серьги в горошек", "Кольца 2 шт.", "Браслеты 3 шт.", "Кольцо", "Браслет клевер", "Серьги flora"}, "jewelry", "jewelry", 9);
        add("Аксессуары", "Очки", new String[]{"Солнцезащитные очки трапецевидной формы", "Солнцезащитные очки с ромбовидными линзами", "Очки трапецевидной формы", "Овальные очки", "Массивные солнцезащитные очки", "Очки овальные", "Крупные солнцезащитные очки", "Декоратиные очки", "Крупные солнцезащитные очки"}, "glasses", "glasses", 9);
        return products;
    }

    private void add(String section, String category, String[] names, String type, String prefix, int count) {
        int startId = products.size() + 1;
        for (int index = 0; index < count; index++) {
            int productNumber = index + 1;
            int price = 1990 + ((startId + index) % 9) * 1350;
            boolean onSale = (startId + index) % 3 == 0;
            String color = colorFor(type, index);
            products.add(new Product(startId + index, names[index], section, category, type, price, color, materialFor(type, index), onSale, 100 - index, images(prefix, productNumber, count)));
        }
    }

    private String[] images(String prefix, int number, int count) {
        if ("bag".equals(prefix) || "jewelry".equals(prefix) || "glasses".equals(prefix)) {
            return new String[]{"res:" + prefix + number};
        }
        return new String[]{"res:" + prefix + number + "_1", "res:" + prefix + number + "_2", "res:" + prefix + number + "_3"};
    }

    private String colorFor(String type, int index) {
        if ("top".equals(type)) return topColors[index % topColors.length];
        if ("sweater".equals(type)) return sweaterColors[index % sweaterColors.length];
        if ("pants".equals(type)) return pantsColors[index % pantsColors.length];
        if ("skirt".equals(type)) return skirtColors[index % skirtColors.length];
        if ("bag".equals(type)) return bagColors[index % bagColors.length];
        if ("jewelry".equals(type)) return jewelryColors[index % jewelryColors.length];
        if ("glasses".equals(type)) return glassesColors[index % glassesColors.length];
        return dressColors[index % dressColors.length];
    }

    private String materialFor(String type, int index) {
        if ("jewelry".equals(type)) {
            return index % 2 == 0 ? "бижутерный сплав" : "жемчуг";
        }
        if ("bag".equals(type)) {
            return index % 2 == 0 ? "экокожа" : "текстиль";
        }
        if ("glasses".equals(type)) {
            return index % 2 == 0 ? "ацетат" : "металл";
        }
        String[] materials = {"вискоза", "хлопок", "полиэстер", "трикотаж"};
        return materials[index % materials.length];
    }
}
