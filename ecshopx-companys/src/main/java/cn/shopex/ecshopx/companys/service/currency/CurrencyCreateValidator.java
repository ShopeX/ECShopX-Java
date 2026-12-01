/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.companys.service.currency;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import java.util.regex.Pattern;

/**
 * 货币创建参数校验。
 *
 * <p>ECX-11510 起管理端改为手工录入币种（全称/代码/符号），创建不再受 {@link CurrencyPresetCatalog}
 * 白名单限制：货币代码改为格式校验（{@value #CODE_MIN_LENGTH}-{@value #CODE_MAX_LENGTH} 位大写字母），
 * 并限制全称与符号长度，长度上限与管理端输入框 maxlength 保持一致。
 *
 * <p>{@link CurrencyPresetCatalog} 作为币种字典提供候选清单与元数据（全称/符号/小数位），
 * 并可补全未显式传入的全称与符号；但**创建准入不依赖字典**，未知代码同样可创建。
 */
public final class CurrencyCreateValidator {

	/** 货币代码允许的最小长度（如 KRW、CNY）。 */
	public static final int CODE_MIN_LENGTH = 2;

	/** 货币代码允许的最大长度。 */
	public static final int CODE_MAX_LENGTH = 5;

	/** 货币全称允许的最大长度，与管理端输入框 maxlength 一致。 */
	public static final int TITLE_MAX_LENGTH = 20;

	/** 货币符号允许的最大长度，与管理端输入框 maxlength 一致。 */
	public static final int SYMBOL_MAX_LENGTH = 5;

	private static final Pattern CODE_PATTERN =
			Pattern.compile("^[A-Z]{" + CODE_MIN_LENGTH + "," + CODE_MAX_LENGTH + "}$");

	private CurrencyCreateValidator() {
	}

	/**
	 * 校验货币代码：必填，且为 2-5 位大写字母（如 KRW、CNY、USDT）。
	 *
	 * <p>调用方需先做去空格与大写归一，避免小写输入被判为非法。
	 */
	public static void validateCurrencyCode(String currency) {
		if (currency == null || currency.isEmpty()) {
			throw new BadRequestException("货币代码必填");
		}
		if (!CODE_PATTERN.matcher(currency).matches()) {
			throw new BadRequestException(
					"货币代码格式不正确，需为 " + CODE_MIN_LENGTH + "-" + CODE_MAX_LENGTH + " 位大写字母");
		}
	}

	/** 校验货币全称长度；未传（null）时不校验，兼容历史调用方。 */
	public static void validateTitle(String title) {
		if (title != null && title.length() > TITLE_MAX_LENGTH) {
			throw new BadRequestException("货币全称不能超过 " + TITLE_MAX_LENGTH + " 个字符");
		}
	}

	/** 校验货币符号长度；未传（null）时不校验，兼容历史调用方。 */
	public static void validateSymbol(String symbol) {
		if (symbol != null && symbol.length() > SYMBOL_MAX_LENGTH) {
			throw new BadRequestException("货币符号不能超过 " + SYMBOL_MAX_LENGTH + " 个字符");
		}
	}

	public static void validateNotDuplicate(CurrencyExchangeRate existing) {
		if (existing != null) {
			throw new ResourceException("该币种已存在");
		}
	}
}
