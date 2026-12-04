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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；checkChief result（命中团长时：chief 22 键 + distributors；regions 双键 JSON 解析；**支付宝/银行卡四键明文**）。
 * 副作用：命中 user_id=0 且手机号匹配的预绑定行 → 认领 UPDATE user_id；会员名/头像与 chief 不一致 → 同步 UPDATE（0 行 → 422 未查询到更新数据）。
 */
@Schema(name = "CommunityCheckChiefResult")
public class CommunityCheckChiefResultDoc {

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long chief_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long company_id;

	@Schema(description = "DB 原值（可 null）")
	public String chief_name;

	@Schema(description = "DB 原值（可 null）")
	public String chief_avatar;

	@Schema(description = "DB 原值（可 null）")
	public String chief_mobile;

	@Schema(description = "DB 原值（可 null）")
	public String chief_desc;

	@Schema(description = "DB 原值（可 null）")
	public String chief_intro;

	@Schema(description = "DB 原值（可 null）")
	public String province;

	@Schema(description = "DB 原值（可 null）")
	public String city;

	@Schema(description = "DB 原值（可 null）")
	public String area;

	@Schema(description = "区域（**JSON 解析**；null/非字符串/空白/非法 → []）", nullable = true)
	public Object regions_id;

	@Schema(description = "区域（**JSON 解析**；null/非字符串/空白/非法 → []）", nullable = true)
	public Object regions;

	@Schema(description = "DB 原值（可 null）")
	public String address;

	@Schema(description = "DB 原值（可 null）")
	public String lng;

	@Schema(description = "DB 原值（可 null）")
	public String lat;

	@Schema(description = "DB 原值（缺省 0L）")
	public Long user_id;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer created_at;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer updated_at;

	@Schema(description = "结算账户信息（DB 原值明文透出，可 null）")
	public String alipay_name;

	@Schema(description = "结算账户信息（DB 原值明文透出，可 null）")
	public String alipay_account;

	@Schema(description = "结算账户信息（DB 原值明文透出，可 null）")
	public String bank_name;

	@Schema(description = "结算账户信息（DB 原值明文透出，可 null）")
	public String bankcard_no;

	@Schema(description = "绑定店铺（**首个** formatted 店铺行对象〔79 键上限，见 CommunityChiefDistributorRow〕；绑定含 0 且无有效店 → {distributor_id:0,name:平台自营}；无绑定 → []）", example = "{\"distributor_id\":0,\"name\":\"平台自营\"}")
	public Object distributors;
}
