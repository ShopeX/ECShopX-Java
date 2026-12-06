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
 * 仅 OpenAPI 文档；会员地址行（MemberAddressResponseMaps.toRow 17 键；地址增删改查端点共用）。
 */
@Schema(name = "MembersFrontAddressRow", description = "地址行 17 键")
public class MembersFrontAddressRowDoc {

	@Schema(description = "地址 ID", nullable = true)
	public Long address_id;

	@Schema(description = "公司 ID", nullable = true)
	public Long company_id;

	@Schema(description = "用户 ID", nullable = true)
	public Long user_id;

	@Schema(description = "收货人姓名", nullable = true)
	public String username;

	@Schema(description = "手机号", nullable = true)
	public String telephone;

	@Schema(description = "区域（库值，创建时未写 → null）", nullable = true)
	public String area;

	@Schema(description = "省份", nullable = true)
	public String province;

	@Schema(description = "城市", nullable = true)
	public String city;

	@Schema(description = "区/县", nullable = true)
	public String county;

	@Schema(description = "详细地址", nullable = true)
	public String adrdetail;

	@Schema(description = "邮编（未传 → null）", nullable = true)
	public String postalCode;

	@Schema(description = "是否默认（布尔；首条恒 true）", nullable = true)
	public Boolean is_def;

	@Schema(description = "创建时间（epoch 秒）", nullable = true)
	public Long created;

	@Schema(description = "更新时间（epoch 秒）", nullable = true)
	public Long updated;

	@Schema(description = "第三方数据（未传 → null）", nullable = true)
	public String third_data;

	@Schema(description = "经度（地理编码，失败空串）", nullable = true)
	public String lng;

	@Schema(description = "纬度（同上）", nullable = true)
	public String lat;
}
