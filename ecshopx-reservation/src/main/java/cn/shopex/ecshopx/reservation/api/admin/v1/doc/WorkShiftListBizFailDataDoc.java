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
 * 仅 OpenAPI 文档；排班列表参数/业务失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "WorkShiftListBizFailData")
public class WorkShiftListBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：店铺id必填，・周期时间必填，（批「，」连接末尾带「，」）/ 周期时间格式无效（dateData 非「起秒-止秒」两段整数）/"
			+ " 店铺id格式无效（有资源位时 shopId 非数字）/ 默认排班数据解析失败（default_work_shift 数据非法）",
			example = "周期时间格式无效")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
