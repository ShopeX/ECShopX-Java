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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；资源位行（resourceLevelToMap 恒 11 键，驼峰；**companyId/shopId/quantity 为字符串**）。
 * 仅 reservation_mode=1 且 status=active 出现；命中预约记录时追加 record（记录行数组）+ timedata（beginTime 字符串数组）→ 13 键。
 */
@Schema(name = "ReservationListResourceRow")
public class ReservationListResourceRowDoc {

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String companyId;

	@Schema(description = "资源位 ID", example = "3")
	public Long resourceLevelId;

	@Schema(description = "门店 ID（**字符串**；可 null）", example = "5")
	public String shopId;

	@Schema(description = "门店名", example = "示例门店")
	public String shopName;

	@Schema(description = "资源位名", example = "包厢A")
	public String name;

	@Schema(description = "描述", example = "可容纳 6 人")
	public String description;

	@Schema(description = "状态（查询限定 active）", example = "active")
	public String status;

	@Schema(description = "图片 URL", example = "https://cdn.example.com/room.jpg")
	public String imageUrl;

	@Schema(description = "数量（**字符串**，缺省 1）", example = "1")
	public String quantity;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "【条件键：命中预约记录】记录行数组（22 键）")
	public java.util.List<ReservationListRecordRowDoc> record;

	@Schema(description = "【条件键：record 非空】各记录 beginTime 数组（可含 null）", example = "[\"10:00\"]")
	public java.util.List<String> timedata;
}
