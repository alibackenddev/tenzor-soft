package uz.java.tenzorsoft.subscribe_master.annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class ValidateEnums implements ConstraintValidator<ValidEnum, String> {

    private List<String> allowedValues;
    private boolean ignoreCase;


    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        boolean isValid = ignoreCase
                ? allowedValues.stream().anyMatch(v -> v.equalsIgnoreCase(value))
                : allowedValues.contains(value);

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            ConstraintValidatorContext.ConstraintViolationBuilder constraintViolationBuilder = context.buildConstraintViolationWithTemplate(
                    "Noto'g'ri qiymat: '" + value + "'. Ruxsat etilgan qiymatlar: " + allowedValues
            );
            //constraintViolationBuilder.addPropertyNode("status");/// qaysi maydonga tegishli ekanini aniqlashtirish
            constraintViolationBuilder.addConstraintViolation();
        }

        return isValid;
    }

    @Override
    public void initialize(ValidEnum annotation) {
        this.ignoreCase = annotation.ignoreCase();
        this.allowedValues = Arrays.stream(annotation.enumClass().getEnumConstants()).map(Enum::name).toList();
    }
}
