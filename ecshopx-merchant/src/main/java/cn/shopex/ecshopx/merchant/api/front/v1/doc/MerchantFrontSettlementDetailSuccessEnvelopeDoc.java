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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 商户入驻详情成功信封（标准 ApiResult，front MerchantController.getSettlementApplyDetail）。
 * 证据：{@code MerchantSettlementApplyDetailQueryService.getDetail}——toDetailRow 27 键 +
 * 类目富化 3 键（main_category_selection 含 name/parent_id/path、main_category_names、main_category_resolved_level3_ids）= **30 键**。
 * **legal_cert_id/card_id_mask/bank_mobile 解密明文返回**；mobile 与 contact_mobile 同值。
 * 只读；会员通道可能自动新建申请行（写副作用）。
 */
@Schema(name = "MerchantFrontSettlementDetailSuccessEnvelope")
public class MerchantFrontSettlementDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入驻详情行（恒 30 键）")
	public MerchantFrontSettlementDetailRowDoc data;

	@Schema(name = "MerchantFrontSettlementDetailRow", description = "入驻详情行（27 基础 + 3 类目富化；敏感字段解密明文）")
	public static class MerchantFrontSettlementDetailRowDoc {

		@Schema(description = "申请 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "联系人手机号（= contact_mobile 同值）", example = "13800138000")
		public String mobile;

		@Schema(description = "联系人手机号（与 mobile 同值）", example = "13800138000")
		public String contact_mobile;

		@Schema(description = "联系人姓名", nullable = true)
		public String contact_name;

		@Schema(description = "是否同意协议（Boolean）", example = "true")
		public Boolean is_agree_agreement;

		@Schema(description = "入驻类型（enterprise/soletrader；缺省 \"\"）", example = "enterprise")
		public String settled_type;

		@Schema(description = "商户名称", nullable = true)
		public String merchant_name;

		@Schema(description = "统一社会信用代码", nullable = true)
		public String social_credit_code_id;

		@Schema(description = "营业执照注册地址", nullable = true)
		public String license_registered_address;

		@Schema(description = "法定代表人", nullable = true)
		public String license_legal_representative;

		@Schema(description = "法人身份证号（**解密明文**）", nullable = true)
		public String legal_cert_id;

		@Schema(description = "银行账户类型（1 对公/2 对私）", example = "1")
		public String bank_acct_type;

		@Schema(description = "结算银行账号（**解密明文**）", nullable = true)
		public String card_id_mask;

		@Schema(description = "开户银行", nullable = true)
		public String bank_name;

		@Schema(description = "银行预留手机号（**解密明文**）", nullable = true)
		public String bank_mobile;

		@Schema(description = "营业执照图片 URL", nullable = true)
		public String license_url;

		@Schema(description = "手持身份证正面 URL", nullable = true)
		public String legal_certid_front_url;

		@Schema(description = "手持身份证反面 URL", nullable = true)
		public String legal_cert_id_back_url;

		@Schema(description = "结算银行卡正面 URL", nullable = true)
		public String bank_card_front_url;

		@Schema(description = "审核状态（String 1/2/3；缺省 1）", example = "1")
		public String audit_status;

		@Schema(description = "审核备注", nullable = true)
		public String audit_memo;

		@Schema(description = "来源（缺省 h5）", example = "h5")
		public String source;

		@Schema(description = "是否审核商品（Boolean，缺省 true）", example = "true")
		public Boolean audit_goods;

		@Schema(description = "是否禁用（Boolean）", example = "true")
		public Boolean disabled;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", nullable = true)
		public Integer updated;

		@Schema(description = "类目选择富化（[{category_id,level,name,parent_id,path}]；未命中类目 name=\"\"/parent_id=0/path=\"\"）",
				example = "[{\"category_id\":1,\"level\":3,\"name\":\"食品\",\"parent_id\":0,\"path\":\"0-1\"}]")
		public List<Object> main_category_selection;

		@Schema(description = "类目名数组（与 selection 顺序一致；语言相关）", example = "[\"食品\"]")
		public List<String> main_category_names;

		@Schema(description = "解析出的三级类目 ID 数组（去重保序）", example = "[1]")
		public List<Long> main_category_resolved_level3_ids;
	}
}
