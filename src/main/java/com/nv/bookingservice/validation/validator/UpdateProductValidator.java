package com.nv.bookingservice.validation.validator;
import com.nv.bookingservice.api.forms.product.*;
        import com.nv.bookingservice.infrastructure.constants.ProductStatus;
import com.nv.bookingservice.validation.UpdateProductValid;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

public class UpdateProductValidator implements ConstraintValidator<UpdateProductValid, UpdateProductForm> {
    @Override
    public boolean isValid(UpdateProductForm form, ConstraintValidatorContext context)  {

        if (form == null) return true;

        context.disableDefaultConstraintViolation();
        boolean valid = true;
        Integer status = form.getStatus();

        if (status == null) {
            addViolation(context, "status", "status is required");
            valid = false;
        }

        if (!StringUtils.hasText(form.getName())) {
            addViolation(context, "name", "name is required");
            valid = false;
        }

        if (form.getProductTypeId() == null) {
            addViolation(context, "productTypeId", "productTypeId is required");
            valid = false;
        }
        if (status != null && status.equals(ProductStatus.DRAFT.getStatus())) {
            return valid;
        }
        if (form.getTimeDay() == null) {
            addViolation(context, "timeDay", "timeDay is required");
            valid = false;
        }

        if (form.getTimeNight() == null) {
            addViolation(context, "timeNight", "timeNight is required");
            valid = false;
        }

        if (!StringUtils.hasText(form.getShortDescription())) {
            addViolation(context, "shortDescription", "shortDescription is required");
            valid = false;
        }

        if (!StringUtils.hasText(form.getDescription())) {
            addViolation(context, "description", "description is required");
            valid = false;
        }
        if (CollectionUtils.isEmpty(form.getProductLocations())) {
            addViolation(context, "productLocations", "productLocations is required");
            valid = false;
        } else {
            for (int i = 0; i < form.getProductLocations().size(); i++) {
                ProductLocationForm loc = form.getProductLocations().get(i);

                if (!StringUtils.hasText(loc.getIdLocation())) {
                    addViolation(context,
                            "productLocations[" + i + "].idLocation",
                            "idLocation is required");
                    valid = false;
                }

                if (!StringUtils.hasText(loc.getNameLocation())) {
                    addViolation(context,
                            "productLocations[" + i + "].nameLocation",
                            "nameLocation is required");
                    valid = false;
                }
            }
        }
        if (CollectionUtils.isEmpty(form.getThumbnail())) {
            addViolation(context, "thumbnail", "thumbnail is required");
            valid = false;
        }
        if (CollectionUtils.isEmpty(form.getProductImagesDescription())) {
            addViolation(context, "productImagesDescription", "productImagesDescription is required");
            valid = false;
        } else {
            for (int i = 0; i < form.getProductImagesDescription().size(); i++) {
                ProductImagesDescriptionForm img = form.getProductImagesDescription().get(i);

                if (!StringUtils.hasText(img.getUrl())) {
                    addViolation(context,
                            "productImagesDescription[" + i + "].url",
                            "url is required");
                    valid = false;
                }
                if (!StringUtils.hasText(img.getDescription())) {
                    addViolation(context,
                            "productImagesDescription[" + i + "].description",
                            "description is required");
                    valid = false;
                }
            }
        }
        if (!CollectionUtils.isEmpty(form.getProductPolicies())) {
            for (int i = 0; i < form.getProductPolicies().size(); i++) {
                ProductPoliciesForm p = form.getProductPolicies().get(i);

                if (p.getProductTypePolicyId() == null) {
                    addViolation(context,
                            "productPolicies[" + i + "].productTypePolicyId",
                            "productTypePolicyId is required");
                    valid = false;
                }
                if (!StringUtils.hasText(p.getValue())) {
                    addViolation(context,
                            "productPolicies[" + i + "].value",
                            "value is required");
                    valid = false;
                }
            }
        }
        if (CollectionUtils.isEmpty(form.getPackages())) {
            addViolation(context, "packages", "packages is required");
            valid = false;
        } else {
            for (int i = 0; i < form.getPackages().size(); i++) {
                ProductPackageForm pkg = form.getPackages().get(i);

                if (!StringUtils.hasText(pkg.getName())) {
                    addViolation(context,
                            "packages[" + i + "].name",
                            "name is required");
                    valid = false;
                }

                if (pkg.getTicketBookingDeadline() == null) {
                    addViolation(context,
                            "packages[" + i + "].ticketBookingDeadline",
                            "ticketBookingDeadline is required");
                    valid = false;
                }

                if (!StringUtils.hasText(pkg.getDescription())) {
                    addViolation(context,
                            "packages[" + i + "].description",
                            "description is required");
                    valid = false;
                }

                if (!StringUtils.hasText(pkg.getRegulationsCustomer())) {
                    addViolation(context,
                            "packages[" + i + "].regulationsCustomer",
                            "regulationsCustomer is required");
                    valid = false;
                }
                if (CollectionUtils.isEmpty(pkg.getUpPoints())) {
                    addViolation(context,
                            "packages[" + i + "].upPoints",
                            "upPoints is required");
                    valid = false;
                } else {
                    for (int j = 0; j < pkg.getUpPoints().size(); j++) {
                        ProductPackageUpPointForm up = pkg.getUpPoints().get(j);

                        if (up.getCity() == null) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].city",
                                    "city is required");
                            valid = false;
                        }

                        if (up.getWard() == null) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].ward",
                                    "ward is required");
                            valid = false;
                        }

                        if (!StringUtils.hasText(up.getAddress())) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].address",
                                    "address is required");
                            valid = false;
                        }

                        if (up.getCheckInTime() == null) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].checkInTime",
                                    "checkInTime is required");
                            valid = false;
                        }

                        if (up.getLatitude() == null) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].latitude",
                                    "latitude is required");
                            valid = false;
                        }

                        if (up.getLongitude() == null) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].longitude",
                                    "longitude is required");
                            valid = false;
                        }

                        if (!StringUtils.hasText(up.getPickupMethod())) {
                            addViolation(context,
                                    "packages[" + i + "].upPoints[" + j + "].pickupMethod",
                                    "pickupMethod is required");
                            valid = false;
                        }
                    }
                }
                if (!CollectionUtils.isEmpty(pkg.getGroupPackageScheduleForms())) {
                    for (int j = 0; j < pkg.getGroupPackageScheduleForms().size(); j++) {
                        GroupPackageScheduleForm g = pkg.getGroupPackageScheduleForms().get(j);

                        if (CollectionUtils.isEmpty(g.getPackageInfoScheduleForms())) {
                            addViolation(context,
                                    "packages[" + i + "].groupPackageScheduleForms[" + j + "].packageInfoScheduleForms",
                                    "packageInfoScheduleForms is required");
                            valid = false;
                        } else {
                            for (int k = 0; k < g.getPackageInfoScheduleForms().size(); k++) {
                                PackageInfoScheduleForm info = g.getPackageInfoScheduleForms().get(k);
                                if (info.getHours() == null) {
                                    addViolation(context,
                                            "packages[" + i + "].groupPackageScheduleForms[" + j + "].packageInfoScheduleForms[" + k + "].hours",
                                            "hours is required");
                                    valid = false;
                                }
                                if (!StringUtils.hasText(info.getAddress())) {
                                    addViolation(context,
                                            "packages[" + i + "].groupPackageScheduleForms[" + j + "].packageInfoScheduleForms[" + k + "].address",
                                            "address is required");
                                    valid = false;
                                }

                                if (!StringUtils.hasText(info.getDescription())) {
                                    addViolation(context,
                                            "packages[" + i + "].groupPackageScheduleForms[" + j + "].packageInfoScheduleForms[" + k + "].description",
                                            "description is required");
                                    valid = false;
                                }

                                if (CollectionUtils.isEmpty(info.getUrlImages())) {
                                    addViolation(context,
                                            "packages[" + i + "].groupPackageScheduleForms[" + j + "].packageInfoScheduleForms[" + k + "].urlImages",
                                            "urlImages is required");
                                    valid = false;
                                }
                            }
                        }
                    }
                }
                if (CollectionUtils.isEmpty(pkg.getPackageObjectForms())) {
                    addViolation(context,
                            "packages[" + i + "].packageObjectForms",
                            "packageObjectForms is required");
                    valid = false;
                } else {
                    for (int j = 0; j < pkg.getPackageObjectForms().size(); j++) {
                        PackageObjectForm obj = pkg.getPackageObjectForms().get(j);

                        if (obj.getObjectId() == null) {
                            addViolation(context,
                                    "packages[" + i + "].packageObjectForms[" + j + "].objectId",
                                    "objectId is required");
                            valid = false;
                        }

                        if (obj.getListPrice() == null) {
                            addViolation(context,
                                    "packages[" + i + "].packageObjectForms[" + j + "].listPrice",
                                    "listPrice is required");
                            valid = false;
                        }

                        if (obj.getMinimumQuantity() == null) {
                            addViolation(context,
                                    "packages[" + i + "].packageObjectForms[" + j + "].minimumQuantity",
                                    "minimumQuantity is required");
                            valid = false;
                        }

                        if (obj.getMultiples() == null) {
                            addViolation(context,
                                    "packages[" + i + "].packageObjectForms[" + j + "].multiples",
                                    "multiples is required");
                            valid = false;
                        }
                    }
                }
                if (CollectionUtils.isEmpty(pkg.getPackageSurcharges())) {
                    addViolation(context,
                            "packages[" + i + "].packageSurcharges",
                            "packageSurcharges is required");
                    valid = false;
                } else {
                    for (int j = 0; j < pkg.getPackageSurcharges().size(); j++) {
                        PackageSurchargeForm surcharge = pkg.getPackageSurcharges().get(j);

                        if (!StringUtils.hasText(surcharge.getName())) {
                            addViolation(context,
                                    "packages[" + i + "].packageSurcharges[" + j + "].name",
                                    "name is required");
                            valid = false;
                        }

                        if (CollectionUtils.isEmpty(surcharge.getSurchargeChild())) {
                            addViolation(context,
                                    "packages[" + i + "].packageSurcharges[" + j + "].surchargeChild",
                                    "surchargeChild is required");
                            valid = false;
                        } else {
                            for (int k = 0; k < surcharge.getSurchargeChild().size(); k++) {
                                PackageSurchargeForm.SurchargeChild child = surcharge.getSurchargeChild().get(k);

                                if (child.getSurchargeId() == null) {
                                    addViolation(context,
                                            "packages[" + i + "].packageSurcharges[" + j + "].surchargeChild[" + k + "].surchargeId",
                                            "surchargeId is required");
                                    valid = false;
                                }

                                if (child.getPrice() == null) {
                                    addViolation(context,
                                            "packages[" + i + "].packageSurcharges[" + j + "].surchargeChild[" + k + "].price",
                                            "price is required");
                                    valid = false;
                                }
                            }
                        }
                    }
                }
            }
        }

        return valid;
    }

    private void addViolation(
            ConstraintValidatorContext context,
            String field,
            String message
    ) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
