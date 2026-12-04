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
 * 仅 OpenAPI 文档；查看预约记录参数/业务失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "ReservationListBizFailData")
public class ReservationListBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：参数校验失败以「，」连接且**末尾带「，」**——分页页码为整数|最小为1 / 分页每页数据为整数|最小为1|最大100 /"
			+ " 日期必填（dateDay 缺失/空白）；缺少必填字段: shopId（**键缺失才报**，值空白合法 → IS NULL 查询）；门店id无效（shopId 非数字）",
			example = "日期必填，")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
