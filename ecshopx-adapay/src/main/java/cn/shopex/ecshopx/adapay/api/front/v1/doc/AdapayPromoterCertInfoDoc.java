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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分销员认证信息 data。
 * **无认证行 → 恒 6 键**（member_id=0、四字段空串、cert_status=[]，**无 settle_account_id 键**）；
 * **有认证行 → 恒 7 键**（多 settle_account_id：最新结算账户行 settle_account_id，无结算行 → 空串）。
 * is_data_masking 缺省 true：tel_no=前3+******+第10位起（<3 位补 ******；3..9 位仅前3+******）；card_id=前4+12星+**倒数第2位起 3 位（末位丢弃，代码原样）**（<5 位原样）；cert_id=仅留末位其余星；card_name=仅留末字其余星（单字原样）。is_data_masking=0/空白 → 明文。
 */
@Schema(name = "AdapayPromoterCertInfo")
public class AdapayPromoterCertInfoDoc {

	@Schema(description = "认证会员行 id（无认证行 → 0）", example = "1")
	public Long member_id;

	@Schema(description = "手机号（缺省脱敏；无结算行 → 空串）", example = "138******00")
	public String tel_no;

	@Schema(description = "银行卡号（缺省脱敏：前4+12星+倒数第2位起3位，末位丢弃；无结算行 → 空串）", example = "6222************000")
	public String card_id;

	@Schema(description = "身份证号（缺省脱敏：仅留末位；无结算行 → 空串）", example = "*****************X")
	public String cert_id;

	@Schema(description = "持卡人姓名（缺省脱敏：仅留末字；无结算行 → 空串）", example = "*三")
	public String card_name;

	@Schema(description = "结算账户 id（**条件键：仅有认证行时出现**；无结算行 → 空串）", example = "6666000123456789")
	public String settle_account_id;

	@Schema(description = "认证状态（有认证行 → 6 键对象见 AdapayPromoterCertStatus；无认证行 → 空数组 []）", example = "{\"audit_state\":\"E\",\"audit_value\":\"AUDIT_SUCCESS\",\"audit_desc\":\"\",\"error_info\":\"\",\"create_time\":\"1767225600\",\"update_time\":\"1767225600\"}")
	public Object cert_status;
}
