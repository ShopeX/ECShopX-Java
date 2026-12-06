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
 * 仅 OpenAPI 文档；H5 保存商户入驻信息入参（front MerchantController.saveSettlementApply，@FlexibleBody Map）。
 * 合并：query/form 铺底 → JSON body 覆盖（无 Origin 覆写）。**按 path step 分支读取键集**：
 * step=1：settled_type（enterprise/soletrader，且须在平台 settled_type 白名单）+ main_category_selection（类目数组，goods port 校验级别/归一）；
 * step=2：执照/法人/联系人/银行 15 键（必填集见各字段；bank_acct_type=1 对公须 bank_name，=2 对私须 bank_mobile；
 * social_credit_code_id/legal_cert_id 须 18 位；contact_mobile 查重+主操作员占用检查；legal_cert_id/card_id_mask/bank_mobile 加密存储）；
 * step=3：submit（true/"true"，确认提交审核；disabled=false，审核失败态回置审核中）。
 * 审核中态 step1/2 保存会置 disabled=true；已过审（audit_status=2）不可再改。
 */
@Schema(name = "MerchantFrontSettlementSaveBody", description = "保存入驻信息入参（按 step 分支：1 类型类目 / 2 执照银行 15 键 / 3 submit）")
public class MerchantFrontSettlementSaveBodyDoc {

	@Schema(description = "【step1 必填】入驻类型（enterprise 企业 / soletrader 个体户；须在平台 settled_type 白名单，否则 422 入驻类型错误，请确认后重新提交）",
			example = "enterprise")
	public String settled_type;

	@Schema(description = "【step1 必填】商户类目选择（数组 [{category_id,level}]；空 → 422 商户类目必填；级别/格式错 → 422 商户类目级别不正确/格式不正确；须管理分类下类目）",
			example = "[{\"category_id\":1,\"level\":3}]")
	public List<Object> main_category_selection;

	@Schema(description = "【step2 必填】营业执照注册地址（空 → 422 营业执照注册地址必填）")
	public String license_registered_address;

	@Schema(description = "【step2 必填】法定代表人（空 → 422 法定代表人必填）")
	public String license_legal_representative;

	@Schema(description = "【step2 必填】商户名称（空 → 422 商户名称必填）")
	public String merchant_name;

	@Schema(description = "【step2 必填】统一社会信用代码（须 18 位；重复 → 422 统一社会信用代码已存在，请检查后再重新提交）",
			example = "91310000MA1FL0000X")
	public String social_credit_code_id;

	@Schema(description = "【step2 必填】联系人姓名")
	public String contact_name;

	@Schema(description = "【step2 必填】联系人手机号（中国手机号；申请重复 → 422 账号的手机号已经存在，请确认后再重试；被其他商户主操作员占用 → 422 该手机号已被使用）",
			example = "13800138000")
	public String contact_mobile;

	@Schema(description = "【step2 必填】法人身份证号（须 18 位；加密存储）")
	public String legal_cert_id;

	@Schema(description = "【step2 必填】营业执照图片 URL")
	public String license_url;

	@Schema(description = "【step2 必填】手持身份证正面 URL")
	public String legal_certid_front_url;

	@Schema(description = "【step2 必填】手持身份证反面 URL")
	public String legal_cert_id_back_url;

	@Schema(description = "【step2 必填】银行账户类型（1 对公 / 2 对私；其他 → 422 银行账户类型必填）", example = "1")
	public String bank_acct_type;

	@Schema(description = "【step2 必填】结算银行账号（加密存储）")
	public String card_id_mask;

	@Schema(description = "【step2 条件必填】开户银行（bank_acct_type=1 必填）")
	public String bank_name;

	@Schema(description = "【step2 条件必填】银行预留手机号（bank_acct_type=2 必填且须中国手机号；加密存储）")
	public String bank_mobile;

	@Schema(description = "【step2 可选】结算银行卡正面 URL（containsKey 才更新）")
	public String bank_card_front_url;

	@Schema(description = "【step3 必填】确认提交审核（true/\"true\"；否则 422 请确认提交审核）", example = "true")
	public Object submit;
}
