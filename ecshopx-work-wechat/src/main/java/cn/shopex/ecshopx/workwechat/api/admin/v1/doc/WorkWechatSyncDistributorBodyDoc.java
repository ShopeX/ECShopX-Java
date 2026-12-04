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
 * 仅 OpenAPI 文档；同步部门到店铺请求体（@RequestParam 双参，form/query 通道）。
 * department_id：**JSON 数组字符串**（元素须对象；对象形态 → 空列表；标量/非法 JSON/元素非对象 → 400「参数格式错误」；空白 → 422「请至少选择一个部门」）。
 * distributor_id：缺省 0；空白/0 → 新建分支（已绑定同部门的跳过）；非 0 整数 → 改绑分支（先解绑原店铺再绑到指定店铺）；非整数 → 400「参数格式错误」。
 * 副作用：新建 distributor（is_ziti=true/is_valid=true/占位 mobile）或更新绑定 + 事件；返回各店铺服务行数组。
 */
@Schema(name = "WorkWechatSyncDistributorBody")
public class WorkWechatSyncDistributorBodyDoc {

	@Schema(description = "目标店铺 id（缺省 0=按部门新建店铺；非 0=把部门改绑到该店铺）", example = "0", defaultValue = "0")
	public String distributor_id;

	@Schema(description = "部门对象 JSON 数组字符串（元素须对象且 id 正整数）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"id\":2,\"parentid\":1,\"order\":100,\"name\":\"示例门店\"}]")
	public String department_id;
}
