package org.colorcoding.ibas.receiptpayment.rule;

import java.math.BigDecimal;

import org.colorcoding.ibas.bobas.bo.BOIdentifierBuilder;
import org.colorcoding.ibas.bobas.core.IPropertyInfo;

/**
 * 属性的绝对值
 */
public class BusinessRuleMaxProperty
		extends org.colorcoding.ibas.bobas.rule.common.BusinessRuleMaxProperty<BigDecimal> {

	@SafeVarargs
	public BusinessRuleMaxProperty(IPropertyInfo<BigDecimal> maxProperty, IPropertyInfo<BigDecimal>... propertyInfos) {
		super(maxProperty, propertyInfos);
	}

	/**
	 * 按绝对值校验各项金额，上限为空时跳过校验。
	 *
	 * @param context 提供上限、待校验金额和用于定位错误的源对象
	 * @throws Exception 待校验金额为空或绝对值超过上限时抛出
	 */
	@Override
	protected void execute(BusinessRuleContext context) throws Exception {
		if (this.getMaxProperty() == null) {
			return;
		}
		BigDecimal maxValue = context.getInputValue(this.getMaxProperty());
		if (maxValue == null) {
			return;
		}
		maxValue = maxValue.abs();
		for (IPropertyInfo<?> property : this.getInputProperties()) {
			if (property == null || property == this.getMaxProperty()) {
				continue;
			}
			BigDecimal value = (BigDecimal) context.getInputValue(property);
			if (value == null) {
				throw this.createException(context.getSource(), "msg_bobas_business_rule_required_error",
						BOIdentifierBuilder.propertyReference(context.getSource(), property));
			}
			if (maxValue.compareTo(value.abs()) < 0) {
				throw this.createException(context.getSource(), "msg_bobas_business_rule_max_property_error",
						BOIdentifierBuilder.propertyReference(context.getSource(), property),
						BOIdentifierBuilder.propertyReference(context.getSource(), this.getMaxProperty()));
			}
		}
	}
}
