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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 添加地址入参（front MembersController.createAddress，@FlexibleBody Map 仅 body）。
 * 6 必填键正则校验（Resource 422）；地址数 ≥20 → 422 最多添加20个地址。
 * 副作用：地理编码（companyMapGeocodePort，**第三方**，失败留空串）→ 事务 INSERT members_address（首条强制 is_def=1；设默认先清其他默认，清 0 行 → 422 未查询到更新数据）。
 */
@Schema(name = "MembersFrontAddressCreateBody", description = "添加地址入参（11 键；6 必填）")
public class MembersFrontAddressCreateBodyDoc {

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

	@Schema(description = "邮编（可选）")
	public String postalCode;

	@Schema(description = "是否默认（Boolean/0/1/字符串 0/1；其他 → 422 默认地址开启错误；**首条地址强制默认**；设默认时清空其他默认）")
	public Object is_def;

	@Schema(description = "第三方数据（可选；键存在才读）")
	public String third_data;

	@Schema(description = "分销员 user_id（=登录者且 buy_user_id 真值时校验：buy_user_id≠登录者 → 422 无权访问该数据；**实际写入者恒登录者**）")
	public Object promoter_user_id;

	@Schema(description = "购买者 user_id（仅上述校验用，不改写入目标）")
	public Object buy_user_id;
}
