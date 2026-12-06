/**
 * 仅 OpenAPI 文档；H5 修改地址入参（front MembersController.updateAddress，@FlexibleBody Map 仅 body）。
 * 6 必填键正则校验同创建端（各自 422 文案）；is_def/postalCode **键存在语义**（见字段说明）。
 * path address_id：空白 → 422 缺少地址id；非正整数 → 422 地址ID格式不正确（无 fieldErrors）。
 * 副作用：第三方地理编码 → 事务 UPDATE（设默认先清其他默认；查无/更新 0 行/回读缺失 → 422 未查询到更新数据）。
 */

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 添加地址入参（front MembersController.createAddress，@FlexibleBody Map 仅 body）。
 * 6 必填键正则校验（Resource 422）；地址数 ≥20 → 422 最多添加20个地址。
 * 副作用：地理编码（companyMapGeocodePort，**第三方**，失败留空串）→ 事务 INSERT members_address（首条强制 is_def=1；设默认先清其他默认，清 0 行 → 422 未查询到更新数据）。
 */
@Schema(name = "MembersFrontAddressUpdateBody", description = "修改地址入参（8 键；6 必填）")
public class MembersFrontAddressUpdateBodyDoc {

	@Schema(description = "收货人姓名（必填；^[a-z0-9A-Z\u4e00-\u9fa5]+$ → 否则 422 请填写正确的收货人姓名）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String username;

	@Schema(description = "手机号（必填；^1[3456789][0-9]{9}$ → 否则 422 请填写正确的手机号）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String telephone;

	@Schema(description = "省份（必填；中英文数字正则同姓名 → 否则 422 请填写正确的省份）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String province;

	@Schema(description = "城市（必填；同上 → 请填写正确的城市）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String city;

	@Schema(description = "区/县（必填；同上 → 请填写正确的区/县）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String county;

	@Schema(description = "详细地址（必填非空 → 请填写正确的详细地址）", requiredMode = Schema.RequiredMode.REQUIRED)
	public String adrdetail;

	@Schema(description = "邮编（**键存在且非空白才更新**；空白/null 保留原值）")
	public String postalCode;

	@Schema(description = "是否默认（**键存在才更新**；Boolean 原值/Number==1/字符串 true 或 1 → true，**其余一律 false 不抛错**（区别创建端严格校验）；设 true 先清其他默认）")
	public Object is_def;
}
