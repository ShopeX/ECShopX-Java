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
 * 仅 OpenAPI 文档；商家主动占用资源位业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "ReservationCreateBizFailData")
public class ReservationCreateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：必填批（「，」连接末尾带「，」）——门店必选 / 资源位数据必填 / 日期必填 / 时段必选 / 操作类型必填 /"
			+ " 代客预约时，手机号必填 / 代客预约时,预约项目必填；单条——日期必填（归一失败）/ 时段必选（格式非法）/ 用户id格式错误 / 预约未配置（setting 查无/模式 null）/"
			+ " 您预约的门店不存在 / 该门店已经过期无法预约 / 该时段已过期 / 您预约的项目已失效 / 该课程的预约次数已达上限 / 没有可预约的资源 / 预约失败（INSERT 0 行/占用冲突）",
			example = "没有可预约的资源")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
