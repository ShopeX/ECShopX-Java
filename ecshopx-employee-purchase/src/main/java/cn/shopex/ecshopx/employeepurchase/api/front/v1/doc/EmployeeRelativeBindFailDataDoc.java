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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；亲友绑定失败 data（HTTP 200 嵌入 422，ResourceException → DINGO，无 code 键）。文案：邀请码必填（controller）/ 分享链接已失效（ticket 无/解码失败/邀请人非启用员工）/ 活动不存在 / 已经是员工，不可以绑定 / 已经是亲友，不需要重复绑定 / 已达到邀请上限 / 绑定成为亲友失败（insert 非 1 行）/ 其余运行时异常 message 透传（失败均解锁邀请码）。
 */
@Schema(name = "EmployeeRelativeBindFailData")
public class EmployeeRelativeBindFailDataDoc {

	@Schema(description = "错误文案", example = "分享链接已失效")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
