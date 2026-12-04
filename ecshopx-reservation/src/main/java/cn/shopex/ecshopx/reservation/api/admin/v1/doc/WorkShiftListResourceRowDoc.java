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
 * 仅 OpenAPI 文档；resourceLevel 元素 = 资源位行（ResourceLevelListRow 12 键，active 过滤、前 100 条 id DESC）
 * + 星期键（monday..sunday，仅出现的星期；DB 命中/默认占位/休息覆写，见 WorkShiftListShiftCell）。
 */
@Schema(name = "WorkShiftListResourceRow")
public class WorkShiftListResourceRowDoc {

	@Schema(description = "资源位 ID", example = "3")
	public Long resourceLevelId;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String companyId;

	@Schema(description = "门店 ID（**字符串**）", example = "5")
	public String shopId;

	@Schema(description = "门店名快照", example = "示例门店")
	public String shopName;

	@Schema(description = "资源位名", example = "包厢A")
	public String name;

	@Schema(description = "简介", example = "可容纳 6 人")
	public String description;

	@Schema(description = "状态（本端点过滤 active）", example = "active")
	public String status;

	@Schema(description = "图片 URL（可 null）", example = "https://cdn.example.com/room.jpg")
	public String imageUrl;

	@Schema(description = "数量（**字符串**）", example = "1")
	public String quantity;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "服务项目 ID 数组（无关联 → null）", example = "[10,11]")
	public java.util.List<Long> materialIds;

	@Schema(description = "【条件键】周一排班单元格")
	public WorkShiftListShiftCellDoc monday;

	@Schema(description = "【条件键】周二排班单元格")
	public WorkShiftListShiftCellDoc tuesday;

	@Schema(description = "【条件键】周三排班单元格")
	public WorkShiftListShiftCellDoc wednesday;

	@Schema(description = "【条件键】周四排班单元格")
	public WorkShiftListShiftCellDoc thursday;

	@Schema(description = "【条件键】周五排班单元格")
	public WorkShiftListShiftCellDoc friday;

	@Schema(description = "【条件键】周六排班单元格")
	public WorkShiftListShiftCellDoc saturday;

	@Schema(description = "【条件键】周日排班单元格")
	public WorkShiftListShiftCellDoc sunday;
}
