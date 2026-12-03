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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；任务佣金统计导出——total=0 空结果（**裸 JSON {"data":[]}，非 ApiResult**，
 * BrokerageController.exportTaskBrokerageCount:1015-1016）。区别于手机号查无会员的 ApiResult 空预览。
 */
@Schema(name = "PopularizeTaskBrokerageCountExportEmptyBare")
public class PopularizeTaskBrokerageCountExportEmptyBareDoc {

	@Schema(description = "恒空数组（total=0，未生成文件）", example = "[]")
	public List<Object> data;
}