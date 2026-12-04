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
 * 仅 OpenAPI 文档；修改资源状态返回行（toResponseMap，恒 11 键，驼峰；**无 materialIds**）。
 * status 为本次写入值（active/invalid）；其余 DB 原样（companyId/shopId/quantity 字符串）。
 */
@Schema(name = "ResourceLevelSetStatusRow")
public class ResourceLevelSetStatusRowDoc {

	@Schema(description = "资源位 ID", example = "3")
	public Long resourceLevelId;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String companyId;

	@Schema(description = "门店 ID（**字符串**，可 null）", example = "5")
	public String shopId;

	@Schema(description = "门店名快照", example = "示例门店")
	public String shopName;

	@Schema(description = "资源位名", example = "包厢A")
	public String name;

	@Schema(description = "简介", example = "可容纳 6 人")
	public String description;

	@Schema(description = "状态（本次写入值：active/invalid）", example = "active")
	public String status;

	@Schema(description = "图片 URL（可 null）", example = "https://cdn.example.com/room.jpg")
	public String imageUrl;

	@Schema(description = "数量（**字符串**，缺省 1）", example = "1")
	public String quantity;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;
}
