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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；同步成员到导购请求体（@RequestParam 双参，form/query 通道）。
 * user_ids：**企微 userid 字符串 JSON 数组**（非空时逐个调企微 user/get；元素非字符串/标量/非法 JSON → 400「参数格式错误」；对象形态 → 空列表）；
 * 空白时走 department_id 分支（Long 解析，非整数 → 400；企微 user/list fetch_child=0 取部门成员）。
 * 同步规则：成员 mobile 空白跳过；main_department 未绑定店铺 → 422「企微成员{name}所属主部门尚未绑定店铺，无法同步」；手机号已绑定管理员/核销员/其他类型 → 专属 422 文案。
 */
@Schema(name = "WorkWechatSyncSalespersonBody")
public class WorkWechatSyncSalespersonBodyDoc {

	@Schema(description = "部门 id（user_ids 空白时生效；缺省 0；非整数 → 400）", example = "2", defaultValue = "0")
	public String department_id;

	@Schema(description = "企微 userid 字符串 JSON 数组（非空优先；元素须字符串）", example = "[\"WangWu\",\"LiSi\"]")
	public String user_ids;
}
