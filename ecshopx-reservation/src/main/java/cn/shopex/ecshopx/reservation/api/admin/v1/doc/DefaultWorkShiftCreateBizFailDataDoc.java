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
 * 仅 OpenAPI 文档；新增门店默认排班业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "DefaultWorkShiftCreateBizFailData")
public class DefaultWorkShiftCreateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：门店id必填 / shop_id 格式无效 / 排班数据不能为空 / 排班数据格式无效 / 排班数据项格式无效 /"
			+ " 排班数据项 name 不能为空 / 排班数据项 value 不能为空 / 排班数据项 value 格式无效 / 您预约的门店不存在 / 店铺已经过期，无法完成排班 /"
			+ " 门店营业时段 hour 缺失或格式无效 / 门店营业时段格式无效，需为「开始-结束」以短横线分隔 / 营业时段或班次时间格式无效: {time} /"
			+ " {周N}的排班时间超出门店开店时间:{hour}（monday..sunday → 周一..周日，其他键原样）",
			example = "周一的排班时间超出门店开店时间:09:00-18:00")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
