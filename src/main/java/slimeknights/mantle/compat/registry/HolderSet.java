package slimeknights.mantle.compat.registry;

//? if <1.18.2 {
/*import slimeknights.mantle.compat.tag.TagKey;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

// Values of a registry, as the class of 1.18.2
public interface HolderSet<T> extends Iterable<Holder<T>> {
  List<Holder<T>> contents();

  default Stream<Holder<T>> stream() {
    return contents().stream();
  }

  default int size() {
    return contents().size();
  }

  default Holder<T> get(int index) {
    return contents().get(index);
  }

  default java.util.Optional<Holder<T>> getRandomElement(java.util.Random random) {
    return size() == 0 ? java.util.Optional.empty() : java.util.Optional.of(get(random.nextInt(size())));
  }

  default boolean contains(Holder<T> holder) {
    return contents().contains(holder);
  }

  @Override
  default Iterator<Holder<T>> iterator() {
    return contents().iterator();
  }

  // The values of a tag
  record Named<T>(TagKey<T> key, List<Holder<T>> contents) implements HolderSet<T> {}
}
*///?}
