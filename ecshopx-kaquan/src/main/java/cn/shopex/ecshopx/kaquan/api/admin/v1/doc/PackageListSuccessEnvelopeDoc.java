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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取卡券包列表成功信封（标准 ApiResult，PackageController.getList）。
 * data 固定 2 键：total_count/list；过滤 company_id + row_status=1 + title 模糊（可选），created DESC；
 * total_count=0 时不执行分页查询，list=[]。只读。
 */
@Schema(name = "PackageListSuccessEnvelope")
public class PackageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "券包分页数据")
	public PackageListDataDoc data;

	@Schema(name = "PackageListData")
	public static class PackageListDataDoc {

		@Schema(description = "符合条件的券包总数（row_status=1，selectCount）", example = "1")
		public Long total_count;

		@Schema(description = "券包行（当前页，created DESC；总数 0 时空数组）")
		public List<PackageListRowDoc> list;
	}
}