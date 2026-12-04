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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；报名审核业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceRegistrationReviewBizFailData")
public class SelfserviceRegistrationReviewBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 报名记录id不能为空 / 审核结果必填 / 拒绝原因必填 / 操作太频繁，请稍后再试（Redis 3s 防重）/报名记录不存在 / 当前状态无需审核（非 pending）/ 未查询到更新数据（影响 0 行或通过后活动缺失/积分回写 0 行）/积分・白名单内部异常原文案（ResourceException 透传）",
			example = "当前状态无需审核")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
