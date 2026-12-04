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
 * 仅 OpenAPI 文档；新增门店默认排班请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。**upsert 整包覆盖**：defaultData 转 {name:{typeId:value 字符串}} 序列化后整体替换旧数据。
 */
@Schema(name = "DefaultWorkShiftCreateBody")
public class DefaultWorkShiftCreateBodyDoc {

	@Schema(description = "门店 ID（下划线键优先，shopId 回退；**必填**；缺失 → 422「门店id必填」；非数字 → 422「shop_id 格式无效」；"
			+ "门店查无/跨公司 → 422「您预约的门店不存在」；过期 → 422「店铺已经过期，无法完成排班」）",
			example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object shop_id;

	@Schema(description = "门店 ID 备用键（仅 shop_id 为 null 时读取）", example = "5")
	public Object shopId;

	@Schema(description = "默认排班数组（**必填非空数组**；缺失/null/空 → 422「排班数据不能为空」；非数组 → 422「排班数据格式无效」；"
			+ "元素非对象 → 422「排班数据项格式无效」；每项 name/value 校验见元素 schema；**每个非休息班次须在门店 hour 营业窗内**，"
			+ "超出 → 422「{周N}的排班时间超出门店开店时间:{hour}」）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<DefaultWorkShiftCreateItemDoc> defaultData;
}
