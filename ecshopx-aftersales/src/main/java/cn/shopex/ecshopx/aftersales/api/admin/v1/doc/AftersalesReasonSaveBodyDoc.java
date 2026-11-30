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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；售后原因列表保存请求体（{@code ReasonController.Saveset} 实际消费的 2 键）。
 * JSON body 与 query/form 双通道合并（body 优先）。reason 原样 JSON 序列化写 Redis，
 * 服务端不校验数组形状；列表读取端仅接受字符串数组，其他形状读取时按 [] 处理。
 */
@Schema(name = "AftersalesReasonSaveBody", description = "售后原因保存入参（2 键；query/form 与 JSON body 等价合并，body 优先）")
public class AftersalesReasonSaveBodyDoc {

	@ArraySchema(
			schema = @Schema(type = "string", example = "不想要了"),
			arraySchema =
					@Schema(
							description =
									"原因文案数组（原样序列化写 Redis aftersalesreason_{lang}{company_id}，覆盖旧值；"
											+ "服务端不校验形状，但读取端仅接受字符串数组；缺失时写入 null，读取按未配置 []）"))
	public List<String> reason;

	@Schema(description = "语言切片（如 zh-CN/en-US；缺省/空白按 zh-CN；zh 使用无语言后缀的历史键）", example = "zh-CN")
	public String country_code;
}