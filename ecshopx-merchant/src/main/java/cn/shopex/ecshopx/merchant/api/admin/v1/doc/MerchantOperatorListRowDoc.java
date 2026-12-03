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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商户账号列表行（恒 6 键）。
 * 证据：{@code MerchantOperatorListQueryService.query}（:88-95 逐键输出）；来源 SQL
 * {@code MerchantOperatorListMapper.xml selectPageByFilter}：merchant INNER JOIN operators ON m.id=o.merchant_id，
 * o.operator_type='merchant' + company 过滤；ORDER BY m.created DESC。
 * mobile 库内密文先解密（SensitiveFieldEncryptor.decrypt）；datapass 屏蔽时仅脱敏 mobile 一键
 * （MerchantDataMasking.applyOperatorMobileMaskIfNeeded）。
 * merchant_name 可被 country_code 对应多语言表译文覆盖（按 merchant_table_id 查，随后该内部键移除不出参）。
 * is_merchant_main 归一化为 Integer 0/1（CompanysMerchantOperatorListQueryService.normalizeMerchantMainFlag:92-108）。
 * JWT 范围：operator_type=merchant → 仅本商户（merchant_id>0 时）；admin → 仅主账号（is_merchant_main=1）；其余 → 公司全部商户账号。
 */
@Schema(name = "MerchantOperatorListRow")
public class MerchantOperatorListRowDoc {

	@Schema(description = "账号 ID（operators.operator_id，bigint）", example = "1")
	public Long operator_id;

	@Schema(description = "手机号（库内密文先解密；datapass 屏蔽时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "密码（operators.password 列原值透传，本方法不解密）", example = "")
	public String password;

	@Schema(description = "商户名称（nullable；country_code 对应多语言表有译文时被覆盖）", example = "示例商户")
	public String merchant_name;

	@Schema(description = "商户入驻类型：enterprise 企业 / soletrader 个体户（缺省空串）", example = "enterprise")
	public String settled_type;

	@Schema(description = "是否商户端超级管理员（Integer，归一化 0/1；null/非法 → 0）", example = "1")
	public Integer is_merchant_main;
}