package lost.and.found

import android.app.Application
import lost.and.found.data.InMemoryItemRepository
import lost.and.found.data.ItemRepository

// Android creates it once, before any screen. So the whole app has one repository.
class LostFoundApplication : Application() {
    val repository: ItemRepository = InMemoryItemRepository()
}
