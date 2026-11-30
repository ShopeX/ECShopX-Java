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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；短信启用/关闭设置请求体（{@code SettingController.setStatus} 消费的 1 键）。
 * Content-Type 含 application/json 时 query/form 与 body 合并（body 优先）；否则仅取 body。
 * 注意：键缺失也会执行（删除开关=关闭），并非无操作。
 */
@Schema(name = "AliyunsmsStatusSetBody", description = "短信开关设置入参（1 键；键缺失=关闭）")
public class AliyunsmsStatusSetBodyDoc {

	@Schema(
			description =
					"开关值（键缺失/null/false → 删除 Redis 开关字段=关闭；true → 存 \"true\"=开启；"
							+ "字符串/数字原样转字符串存储——读取端仅 ==\"true\" 视为开启，其他值均按关闭读出；"
							+ "数组/对象报「参数类型错误: 不接受数组」）",
			example = "true")
	public Object status;
}