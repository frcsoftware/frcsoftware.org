package sources;

public class Enums {
    // [EnumWithoutValues]
    enum EnumWithoutValues {
        A,
        B,
        CAT,
        DOG
    }
    // [/EnumWithoutValues]

    // [EnumWithValues]
    enum EnumWithValues {
        A(1),
        B(2),
        CAT(3.14),
        DOG(9.81)
        ;

        double number;

        EnumWithValues(double number) {
            this.number = number;
        }

        double getNumberTimesTwo() {
            return number * 2;
        }
    }
    // [/EnumWithValues]
}