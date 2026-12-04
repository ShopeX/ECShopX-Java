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
 * 仅 OpenAPI 文档；自提点行（H5 列表形态恒 18 键；**ziti_id/chief_id 字符串化**；regions 双键 JSON 解析〔列表 emptyAsArray=false：空白/非法 → null〕；is_default 0/1）。
 */
@Schema(name = "CommunityChiefZitiRow")
public class CommunityChiefZitiRowDoc {

	@Schema(description = "自提点 id（**字符串**；null → null）", example = "1")
	public String ziti_id;

	@Schema(description = "团长 id（**字符串**）", example = "10")
	public String chief_id;

	@Schema(description = "自提点名", example = "小区东门自提点")
	public String ziti_name;

	@Schema(description = "省（可 null）", nullable = true)
	public String province;

	@Schema(description = "市（可 null）", nullable = true)
	public String city;

	@Schema(description = "区（可 null）", nullable = true)
	public String area;

	@Schema(description = "区域 id（JSON 解析；**列表空白/非法 → null**）", nullable = true)
	public Object regions_id;

	@Schema(description = "区域（JSON 解析；同上）", nullable = true)
	public Object regions;

	@Schema(description = "地址", example = "某路 1 号")
	public String address;

	@Schema(description = "纬度（字符串；可 null）", nullable = true)
	public String lat;

	@Schema(description = "经度（字符串；可 null）", nullable = true)
	public String lng;

	@Schema(description = "联系人（可 null）", nullable = true)
	public String ziti_contact_user;

	@Schema(description = "联系手机号（可 null）", nullable = true)
	public String ziti_contact_mobile;

	@Schema(description = "图片（可 null）", nullable = true)
	public String ziti_pics;

	@Schema(description = "默认标记（0/1）", example = "0")
	public Integer is_default;

	@Schema(description = "状态（DB 原值）", nullable = true)
	public String ziti_status;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer created_at;

	@Schema(description = "更新时间秒（可 null）", nullable = true)
	public Integer updated_at;
}
